package com.Helper;

import java.util.HexFormat;

public class GlobalHelper {
    public static void nullCheck(Object ob,String n) throws Exception {
        if (ob == null) throw new Exception(n + " is required");
    }
    public static String convertToHexString(
        byte[] input
    ) {

        return HexFormat.of().formatHex(input);

    }
}
