package com.geodemia.gpscam.security

import android.content.Context
import android.net.Uri
import com.geodemia.gpscam.exif.ProofReader
import com.geodemia.gpscam.support.AppLog

/**
 * One place that turns a photo into a [VerificationOutcome]: read the embedded
 * proof ([ProofReader]) and check it portably ([ProofVerifier]). Shared by the
 * Verify screen, the Gallery per-tile status pass, and Photo Detail so they can
 * never disagree about what "verified" means.
 */
object PhotoVerification {

    fun verify(bytes: ByteArray): VerificationOutcome = try {
        verifyOrThrow(bytes)
    } catch (e: OutOfMemoryError) {
        VerificationOutcome.Unreadable
    } catch (e: Exception) {
        AppLog.w("Verify", "verification failed to run", e)
        VerificationOutcome.Unreadable
    }

    private fun verifyOrThrow(bytes: ByteArray): VerificationOutcome {
        val payload = ProofReader.read(bytes) ?: return VerificationOutcome.NoProof
        val claims = payload.claims
        // v1 proofs carry no claims, so skip the second EXIF parse entirely.
        val observed = if (claims != null) ProofReader.readObserved(bytes) else null
        when (ProofVerifier.check(bytes, payload, observed)) {
            ProofVerifier.Check.MATCH -> return VerificationOutcome.Untampered(payload)
            // The check itself failed: "couldn't check", never "edited".
            ProofVerifier.Check.ERROR -> return VerificationOutcome.Unreadable
            ProofVerifier.Check.MISMATCH -> Unit
        }
        // No GPS/time to compare at all: distinguish "metadata gone" from "metadata changed".
        if (claims != null && observed != null && !observed.hasAny() &&
            ProofVerifier.verify(bytes, payload, ObservedMeta(claims.latitude, claims.longitude, Math.floorDiv(claims.epochMs, 1000L)))
        ) return VerificationOutcome.MetadataUnavailable(payload)
        return VerificationOutcome.Edited(payload)
    }

    fun verifyUri(context: Context, uri: Uri): VerificationOutcome {
        val bytes = OriginalBytes.read(context, uri) ?: return VerificationOutcome.Unreadable
        return verify(bytes)
    }

    /**
     * Streams a video file from [uri] and verifies its SHA-256 and ECDSA signature
     * against the stored [item] row in the local database.
     */
    fun verifyVideoUri(context: Context, uri: Uri, item: com.geodemia.gpscam.data.PhotoEntity): VerificationOutcome {
        if (item.signatureBase64.isBlank()) return VerificationOutcome.NoProof
        val actualHash = runCatching {
            context.contentResolver.openInputStream(uri)?.use { PhotoIntegrity.hashStream(it) }
        }.getOrNull() ?: return VerificationOutcome.Unreadable

        val claims = ProofClaims(item.latitude, item.longitude, item.capturedAtEpochMs)
        val pubKey = PhotoIntegrity.devicePublicKeyBase64OrNull().orEmpty()
        val iso = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.US).apply {
            timeZone = java.util.TimeZone.getTimeZone("UTC")
        }.format(java.util.Date(item.capturedAtEpochMs))
        val payload = com.geodemia.gpscam.exif.SignedPayload(
            version = com.geodemia.gpscam.exif.UserCommentCodec.VERSION,
            alg = com.geodemia.gpscam.exif.UserCommentCodec.ALG,
            sha256Hex = item.sha256Hash,
            signatureBase64 = item.signatureBase64,
            publicKeyBase64 = pubKey,
            timestampIso = iso,
            claims = claims
        )
        val hashMatches = actualHash.equals(item.sha256Hash, ignoreCase = true)
        val sigOk = pubKey.isNotEmpty() && PhotoIntegrity.verifySignature(pubKey, claims, actualHash, item.signatureBase64)
        return if (hashMatches && sigOk) VerificationOutcome.Untampered(payload)
        else VerificationOutcome.Edited(payload)
    }
}
