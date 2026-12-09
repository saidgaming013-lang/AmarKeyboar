package com.amarkeyboard.ime.layout;

import java.util.HashMap;
import java.util.Map;

public class BanglaLogicHelper {

    public static boolean isConsonant(String ch) {
        return "কখগঘঙচছজঝঞটঠডঢণতথদধনপফবভমযরলশষসহড়ঢ়য়".contains(ch);
    }

    public static String[][] getBanglaRows(String selected) {
        String[] top = (selected != null)
            ? new String[]{selected, selected + "া", selected + "ি", selected + "ী", selected + "ু", selected + "ূ", selected + "ে", selected + "ৈ", selected + "ো", selected + "ৌ"}
            : new String[]{"অ", "আ", "ই", "ঈ", "উ", "ঊ", "এ", "ঐ", "ও", "ঔ"};
        return new String[][]{
            top,
            {"ক", "খ", "গ", "ঘ", "ঙ", "চ", "ছ", "জ", "ঝ", "ঞ"},
            {"ট", "ঠ", "ড", "ঢ", "ণ", "ত", "থ", "দ", "ধ", "ন"},
            {"প", "ফ", "ব", "ভ", "ম", "য", "র", "ল", "শ", "ষ"},
            {"স", "হ", "ড়", "ঢ়", "য়", "ৎ", "্য", "ৃ", "ং", "⌫"}
        };
    }

    public static String[][] getEnglishRows() {
        return new String[][]{
            {"1", "2", "3", "4", "5", "6", "7", "8", "9", "0"},
            {"q", "w", "e", "r", "t", "y", "u", "i", "o", "p"},
            {"a", "s", "d", "f", "g", "h", "j", "k", "l"},
            {"⇧", "z", "x", "c", "v", "b", "n", "m", "⌫"}
        };
    }

    public static String[] getConjuncts(String key) {
        Map<String, String[]> m = new HashMap<>();
        m.put("ক", new String[]{"ক্ত", "ক্ল", "ক্ষ", "ক্র", "ক্ক"});
        m.put("ত", new String[]{"ত্ত", "ত্ম", "ত্ব", "ত্র", "ন্ত"});
        m.put("ন", new String[]{"ন্দ", "ন্ধ", "ন্ন", "ন্ত", "ন্ম"});
        m.put("ম", new String[]{"ম্প", "ম্ম", "ম্ল", "ম্ভ", "ম্র"});
        m.put("স", new String[]{"স্প", "স্ক", "স্ত", "স্থ", "স্ব"});
        m.put("ল", new String[]{"ল্ল", "ল্প", "ল্ক", "ল্ট"});
        m.put("ব", new String[]{"ব্ব", "ব্দ", "ব্ধ", "ব্র"});
        return m.get(key);
    }

    public static String[] getPredictions(String w) {
        Map<String, String[]> d = new HashMap<>();
        d.put("আ", new String[]{"আ", "আমার", "আমি"});
        d.put("আম", new String[]{"আম", "আমার", "আমি"});
        d.put("ক", new String[]{"ক", "কোন", "কিন্তু"});
        d.put("কি", new String[]{"কি", "কিন্তু", "কিছু"});
        d.put("ত", new String[]{"ত", "তোমার", "তুমি"});
        d.put("ভ", new String[]{"ভালো", "ভালোবাসি", "ভাই"});
        return d.getOrDefault(w, new String[]{w, w + "ের", w + "কে"});
    }
}
