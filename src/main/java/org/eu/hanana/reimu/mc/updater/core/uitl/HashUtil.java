package org.eu.hanana.reimu.mc.updater.core.uitl;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.util.HexFormat;

public class HashUtil {

    public static String sha1(Path file) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-1");

        try (InputStream in = Files.newInputStream(file);
             DigestInputStream dis = new DigestInputStream(in, md)) {

            dis.transferTo(OutputStream.nullOutputStream());
        }

        return HexFormat.of().formatHex(md.digest());
    }
    public static String sha512(Path file) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-512");

        try (InputStream in = Files.newInputStream(file);
             DigestInputStream dis = new DigestInputStream(in, md)) {

            dis.transferTo(OutputStream.nullOutputStream());
        }

        return HexFormat.of().formatHex(md.digest());
    }
    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
