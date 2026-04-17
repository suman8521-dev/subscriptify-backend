package com.suman.backend.service.crypto;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.spec.KeySpec;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import com.suman.backend.exception.ApplicationException;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import static com.suman.backend.common.ApplicationConstants.DOLLOR_SIGN;
import static com.suman.backend.common.ApplicationConstants.SHA_3_512;

@Service
@Slf4j
public class CryptoService {

    public String enc_AES256_SHA256_CBC(String strToEncrypt, String secret_key, String secret_salt) {
        try {
            if (StringUtils.isBlank(strToEncrypt)) {
                log.error("invalid plaintext input is not allowed");
                throw new ApplicationException("invalid plaintext input", HttpStatus.BAD_REQUEST);
            }

            if (StringUtils.isBlank(secret_key) || StringUtils.isBlank(secret_salt)) {
                log.error("invalid secret_key or secret_salt is not allowed");
                throw new ApplicationException("invalid encryption secrets", HttpStatus.BAD_REQUEST);
            }

            byte[] iv = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0};
            IvParameterSpec ivspec = new IvParameterSpec(iv);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            KeySpec spec = new PBEKeySpec(secret_key.toCharArray(), secret_salt.getBytes(), 65536, 256);
            SecretKey tmp = factory.generateSecret(spec);
            SecretKeySpec secretKey = new SecretKeySpec(tmp.getEncoded(), "AES");

            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivspec);
            return Base64.getEncoder()
                    .encodeToString(cipher.doFinal(strToEncrypt.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            log.error("error occurred during encryption | error {}", e);
        }
        return null;
    }

    public String dec_AES256_SHA256_CBC(String encryptedReq, String secret_key, String secret_salt) {

        try {
            if (StringUtils.isBlank(encryptedReq)) {
                log.error("invalid plaintext input is not allowed");
                throw new ApplicationException("invalid plaintext input", HttpStatus.BAD_REQUEST);
            }

            if (StringUtils.isBlank(secret_key) || StringUtils.isBlank(secret_salt)) {
                log.error("invalid secret_key or secret_salt is not allowed");
                throw new ApplicationException("invalid encryption secrets", HttpStatus.BAD_REQUEST);
            }

            IvParameterSpec ivSpec =
                    new IvParameterSpec(new byte[] {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0});
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");

            KeySpec spec = new PBEKeySpec(secret_key.toCharArray(), secret_salt.getBytes(), 65536, 256);
            SecretKeySpec secretKeySpec =
                    new SecretKeySpec(factory.generateSecret(spec).getEncoded(), "AES");
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivSpec);
            return new String(cipher.doFinal(Base64.getDecoder().decode(encryptedReq)));
        } catch (Exception ex) {
            log.error("error occurred while decrypting the encrypted Request | err {}", ex.toString());
        }
        return null;
    }

    public String getPhoneHash(String countryCode, String phoneNumber) {
        return hashText(countryCode + DOLLOR_SIGN + phoneNumber);
    }

    public String hashText(String plainText) {
        return sha3_512_base64(plainText);
    }

    @SneakyThrows
    private String sha3_512_base64(String data) {
        final MessageDigest digest = MessageDigest.getInstance(SHA_3_512);
        final byte[] hashBytes = digest.digest(data.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(hashBytes);
    }
}
