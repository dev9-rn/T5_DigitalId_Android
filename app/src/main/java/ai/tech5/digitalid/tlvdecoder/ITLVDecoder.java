package ai.tech5.digitalid.tlvdecoder;

import ai.tech5.digitalid.utils.SignatureVerifyException;

public interface ITLVDecoder {
    TLVDecodeResult decode(byte[] tlvEncodedData,String jwsJson) throws TLVDecodeException, IllegalArgumentException, SignatureVerifyException;
}
