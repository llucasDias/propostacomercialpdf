package com.caf.proposta.util;

public final class DataUtil {

    private DataUtil() {}

    public static String formatarData (String dataProtheus) {
        if (dataProtheus == null || dataProtheus.trim().isEmpty())
            return null;
        if (dataProtheus.length() != 8)
            return dataProtheus;

        String ano = dataProtheus.substring(0, 4);
        String mes = dataProtheus.substring(4, 6);
        String dia = dataProtheus.substring(6, 8);
        return dia + "-" + mes + "-" + ano;
    }

}