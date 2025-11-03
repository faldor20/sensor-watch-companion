package com.example.sensorwatchcompanion

import android.nfc.Tag
import android.util.Log
import com.st.st25android.AndroidReaderInterface
import com.st.st25sdk.Helper
import com.st.st25sdk.NFCTag
import com.st.st25sdk.STException
import com.st.st25sdk.TagHelper
import com.st.st25sdk.type5.st25dv.ST25DVCTag
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Class performing the discovery of ST25DVC NFC Tags.
 *
 * The input data is an 'android.nfc.Tag'.
 * NFC commands are executed to identify the specific ST25DVC product variant.
 * A ST25SDK NFCTag is then instantiated.
 * 
 * This implementation only supports ST25DVC tag variants:
 * - ST25DV04KC (I/J variants)
 * - ST25DV16KC (I/J variants)
 * - ST25DV64KC (I/J variants)
 */
class TagDiscovery {

    companion object {
        private const val TAG = "TagDiscovery"

        /**
         * Supported ST25DVC product IDs
         */
        private val SUPPORTED_PRODUCTS = setOf(
            TagHelper.ProductID.PRODUCT_ST_ST25DV04KC_I,
            TagHelper.ProductID.PRODUCT_ST_ST25DV04KC_J,
            TagHelper.ProductID.PRODUCT_ST_ST25DV16KC_I,
            TagHelper.ProductID.PRODUCT_ST_ST25DV16KC_J,
            TagHelper.ProductID.PRODUCT_ST_ST25DV64KC_I,
            TagHelper.ProductID.PRODUCT_ST_ST25DV64KC_J
        )
    }

    /**
     * Data class containing the discovered tag information
     */
    data class TagInfo(
        val nfcTag: NFCTag?,
        val productID: TagHelper.ProductID
    )

    /**
     * Result of tag discovery operation
     */
    sealed class DiscoveryResult {
        data class Success(val tagInfo: TagInfo) : DiscoveryResult()
        data class UnsupportedTag(val productID: TagHelper.ProductID) : DiscoveryResult()
        data class Error(val exception: STException) : DiscoveryResult()
        object InvalidTag : DiscoveryResult()
    }

    /**
     * Listener interface for tag discovery completion
     */
    fun interface OnTagDiscoveryCompletedListener {
        fun onTagDiscoveryCompleted(result: DiscoveryResult)
    }

    /**
     * Performs tag discovery asynchronously using coroutines.
     * Should be called from a coroutine scope.
     *
     * @param androidTag The Android NFC tag to discover
     * @param listener Callback listener for discovery completion
     */
    suspend fun discoverTag(
        androidTag: Tag?,
        listener: OnTagDiscoveryCompletedListener
    ) = withContext(Dispatchers.IO) {
        val result = performTagDiscovery(androidTag)
        withContext(Dispatchers.Main) {
            listener.onTagDiscoveryCompleted(result)
        }
    }

    /**
     * Performs synchronous tag discovery.
     * This function performs the actual tag identification and must be called 
     * from a background thread.
     *
     * @param androidTag Tag as defined by Android ('android.nfc.Tag')
     * @return DiscoveryResult indicating success, unsupported tag, or error
     */
    suspend fun performTagDiscovery(androidTag: Tag?): DiscoveryResult = withContext(Dispatchers.IO) {
        Log.v(TAG, "Starting TagDiscovery")

        if (androidTag == null) {
            Log.e(TAG, "androidTag cannot be null!")
            return@withContext DiscoveryResult.InvalidTag
        }

        try {
            val readerInterface = AndroidReaderInterface.newInstance(androidTag)
                ?: return@withContext DiscoveryResult.InvalidTag

            val uid = if (readerInterface.mTagType == NFCTag.NfcTagTypes.NFC_TAG_TYPE_V) {
                Helper.reverseByteArray(androidTag.id)
            } else {
                androidTag.id
            }

            // Identify the product
            val productID = when (readerInterface.mTagType) {
                NFCTag.NfcTagTypes.NFC_TAG_TYPE_V ->
                    TagHelper.identifyTypeVProduct(readerInterface, uid)
                NFCTag.NfcTagTypes.NFC_TAG_TYPE_4A ->
                    TagHelper.identifyType4Product(readerInterface, uid)
                NFCTag.NfcTagTypes.NFC_TAG_TYPE_2 ->
                    TagHelper.identifyIso14443aType2Type4aProduct(readerInterface, uid)
                NFCTag.NfcTagTypes.NFC_TAG_TYPE_4B ->
                    TagHelper.identifyIso14443BProduct(readerInterface, uid)
                else -> TagHelper.ProductID.PRODUCT_UNKNOWN
            }

            Log.d(TAG, "Detected product: $productID")

            // Check if the product is supported (ST25DVC variants only)
            if (productID !in SUPPORTED_PRODUCTS) {
                Log.w(TAG, "Unsupported tag detected: $productID")
                return@withContext DiscoveryResult.UnsupportedTag(productID)
            }

            // Instantiate the ST25DVC tag
            val nfcTag = try {
                ST25DVCTag(readerInterface, uid).apply {
                    // Set the tag name to the product ID if it's an STMicroelectronics tag
                    try {
                        if (manufacturerName == "STMicroelectronics") {
                            name = productID.toString()
                        }
                    } catch (e: STException) {
                        Log.w(TAG, "Could not set tag name", e)
                    }
                }
            } catch (e: STException) {
                Log.e(TAG, "Error instantiating ST25DVCTag", e)
                return@withContext DiscoveryResult.Error(e)
            }
            catch (e: Exception){
                Log.e(TAG, "Error instantiating ST25DVCTag", e)
                return@withContext DiscoveryResult.Error(STException(STException.STExceptionCode.TAG_NOT_IN_THE_FIELD));
            }

            val tagInfo = TagInfo(nfcTag = nfcTag, productID = productID)
            Log.i(TAG, "Successfully discovered ST25DVC tag: $productID")
            DiscoveryResult.Success(tagInfo)

        } catch (e: STException) {
            Log.e(TAG, "STException during tag discovery", e)
            DiscoveryResult.Error(e)
        } catch (e: Exception) {
            Log.e(TAG, "Unexpected exception during tag discovery", e)
            DiscoveryResult.Error(STException(STException.STExceptionCode.TAG_NOT_IN_THE_FIELD))
        }
    }
}


