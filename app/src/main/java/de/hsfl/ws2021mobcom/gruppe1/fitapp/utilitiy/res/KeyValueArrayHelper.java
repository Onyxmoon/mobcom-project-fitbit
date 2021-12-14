package de.hsfl.ws2021mobcom.gruppe1.fitapp.utilitiy.res;

import android.content.Context;

import java.util.HashMap;

public class KeyValueArrayHelper {

    public static HashMap<String, String> keyValueMapStringString(Context context, int keyResource, int valueResource) {
        String[] arrayKey = context.getResources().getStringArray(keyResource);
        String[] arrayValue = context.getResources().getStringArray(valueResource);
        HashMap<String, String> arrays = new HashMap<String, String>();
        for (int i = 0; i < arrayKey.length; i++) {
            arrays.put(arrayKey[i], arrayValue[i]);
        }
        return arrays;
    }
}
