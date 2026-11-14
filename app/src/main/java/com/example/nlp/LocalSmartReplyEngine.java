package com.example.nlp;

import android.content.Context;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * LocalSmartReplyEngine (Java - Compatible con AIDE y Termux)
 *
 * Motor de Procesamiento de Lenguaje Natural (PLN) 100% local y offline.
 * - Sin APIs externas ni servicios en la nube.
 * - Respuestas rápidas inteligentes, autocorrección Levenshtein, resumen extractivo y traducción offline.
 */
public class LocalSmartReplyEngine {

    private static LocalSmartReplyEngine instance;
    private final Map<String, List<String>> intentReplyMap;
    private final List<String> commonDictionary;
    private final Map<String, String> translationMapEsEn;
    private final Map<String, String> translationMapEnEs;

    private LocalSmartReplyEngine() {
        intentReplyMap = new HashMap<>();
        commonDictionary = new ArrayList<>();
        translationMapEsEn = new HashMap<>();
        translationMapEnEs = new HashMap<>();
        initializeKnowledgeBase();
    }

    public static synchronized LocalSmartReplyEngine getInstance() {
        if (instance == null) {
            instance = new LocalSmartReplyEngine();
        }
        return instance;
    }

    private void initializeKnowledgeBase() {
        intentReplyMap.put("saludo", Arrays.asList(
                "¡Hola! ¿Cómo estás?",
                "¡Saludos! Todo bien por acá.",
                "Hola, un gusto saludarte."
        ));

        intentReplyMap.put("pregunta_ubicacion", Arrays.asList(
                "Voy en camino ahora mismo.",
                "Estoy en la oficina.",
                "Llego en 10 minutos.",
                "Sigo en casa."
        ));

        intentReplyMap.put("pregunta_confirmacion", Arrays.asList(
                "Confirmado, cuenta con ello.",
                "De acuerdo, nos vemos.",
                "No podré a esa hora.",
                "¿Podemos reagendarlo?"
        ));

        intentReplyMap.put("pregunta_horario", Arrays.asList(
                "A las 4:00 PM me parece bien.",
                "Mañana por la mañana.",
                "En unos 15 minutos.",
                "Dime qué hora te queda mejor."
        ));

        intentReplyMap.put("gratitud", Arrays.asList(
                "¡Con mucho gusto!",
                "No hay de qué, a la orden.",
                "¡Gracias a ti también!"
        ));

        intentReplyMap.put("despedida", Arrays.asList(
                "Hasta luego, que estés muy bien.",
                "Nos vemos pronto, un abrazo.",
                "Cuídate mucho."
        ));

        intentReplyMap.put("negocio_transferencia", Arrays.asList(
                "Recibido, procedo a verificar.",
                "Comprobante enviado por favor.",
                "Listo, ya quedó registrado."
        ));

        intentReplyMap.put("urgencia", Arrays.asList(
                "¿Qué sucedió? Dime.",
                "Te llamo de inmediato.",
                "Ya estoy atendiendo esto."
        ));

        intentReplyMap.put("general", Arrays.asList(
                "Entendido.",
                "Perfecto, muchas gracias.",
                "De acuerdo.",
                "Te aviso en un momento."
        ));

        String[] words = {
                "hola", "gracias", "por", "favor", "buenos", "dias", "tardes", "noches",
                "reunion", "confirmado", "mensaje", "archivo", "llamada", "urgente",
                "horario", "oficina", "trabajo", "proyecto", "llegando", "camino",
                "perfecto", "excelente", "saludos", "banco", "recibo", "cuenta", "clave"
        };
        Collections.addAll(commonDictionary, words);

        addTranslation("hola", "hello");
        addTranslation("gracias", "thank you");
        addTranslation("por favor", "please");
        addTranslation("buenos dias", "good morning");
        addTranslation("buenas tardes", "good afternoon");
        addTranslation("buenas noches", "good evening");
        addTranslation("de acuerdo", "agreed");
        addTranslation("estoy en camino", "i'm on my way");
        addTranslation("nos vemos", "see you soon");
        addTranslation("reunion confirmada", "meeting confirmed");
        addTranslation("llámame luego", "call me later");
        addTranslation("entendido", "understood");
        addTranslation("cuanto cuesta", "how much does it cost");
        addTranslation("donde estas", "where are you");
    }

    private void addTranslation(String es, String en) {
        translationMapEsEn.put(es.toLowerCase(Locale.ROOT), en);
        translationMapEnEs.put(en.toLowerCase(Locale.ROOT), es);
    }

    public List<String> generateSmartReplies(String incomingMessage) {
        if (incomingMessage == null || incomingMessage.trim().isEmpty()) {
            return intentReplyMap.get("general");
        }

        String normalized = removeAccents(incomingMessage.toLowerCase(Locale.ROOT).trim());

        if (matchesAny(normalized, "donde", "ubicacion", "llegaste", "en camino", "donde estas")) {
            return intentReplyMap.get("pregunta_ubicacion");
        }
        if (matchesAny(normalized, "confirmas", "confirmado", "vienes", "nos vemos?", "puedes", "seguro")) {
            return intentReplyMap.get("pregunta_confirmacion");
        }
        if (matchesAny(normalized, "a que hora", "hora", "cuando", "horario", "manana o")) {
            return intentReplyMap.get("pregunta_horario");
        }
        if (matchesAny(normalized, "transferencia", "deposito", "comprobante", "pago", "factura", "banco")) {
            return intentReplyMap.get("negocio_transferencia");
        }
        if (matchesAny(normalized, "urgente", "emergencia", "ayuda", "rapido", "atencion", "alerta")) {
            return intentReplyMap.get("urgencia");
        }
        if (matchesAny(normalized, "gracias", "muchas gracias", "agradecido", "mil gracias", "te lo agradezco")) {
            return intentReplyMap.get("gratitud");
        }
        if (matchesAny(normalized, "adios", "hasta luego", "nos vemos", "chao", "bye", "hasta manana")) {
            return intentReplyMap.get("despedida");
        }
        if (matchesAny(normalized, "hola", "buen dia", "buenos dias", "buenas tardes", "buenas noches", "hey", "que tal")) {
            return intentReplyMap.get("saludo");
        }

        if (normalized.endsWith("?") || normalized.contains("¿")) {
            return Arrays.asList("Sí, claro que sí.", "No creo que sea posible.", "Déjame revisarlo y te aviso.");
        }

        return intentReplyMap.get("general");
    }

    private boolean matchesAny(String text, String... keywords) {
        for (String kw : keywords) {
            if (text.contains(kw)) {
                return true;
            }
        }
        return false;
    }

    public String getAutoCorrectSuggestion(String inputWord) {
        if (inputWord == null || inputWord.length() < 3) return inputWord;
        String clean = inputWord.toLowerCase(Locale.ROOT).trim();

        if (commonDictionary.contains(clean)) {
            return inputWord;
        }

        String bestMatch = inputWord;
        int minDistance = Integer.MAX_VALUE;

        for (String candidate : commonDictionary) {
            int dist = computeLevenshteinDistance(clean, candidate);
            if (dist < minDistance && dist <= 2) {
                minDistance = dist;
                bestMatch = candidate;
            }
        }

        return bestMatch;
    }

    private int computeLevenshteinDistance(String s1, String s2) {
        int len1 = s1.length();
        int len2 = s2.length();
        int[][] dp = new int[len1 + 1][len2 + 1];

        for (int i = 0; i <= len1; i++) dp[i][0] = i;
        for (int j = 0; j <= len2; j++) dp[0][j] = j;

        for (int i = 1; i <= len1; i++) {
            for (int j = 1; j <= len2; j++) {
                int cost = (s1.charAt(i - 1) == s2.charAt(j - 1)) ? 0 : 1;
                dp[i][j] = Math.min(
                        Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                        dp[i - 1][j - 1] + cost
                );
            }
        }
        return dp[len1][len2];
    }

    public String summarizeConversationOffline(List<String> messages) {
        if (messages == null || messages.isEmpty()) {
            return "No hay mensajes suficientes para generar un resumen.";
        }

        if (messages.size() <= 2) {
            return "Conversación breve: " + String.join(" | ", messages);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("• Puntos clave tratados (").append(messages.size()).append(" mensajes analizados):\n");

        int keyPointsFound = 0;
        for (int i = 0; i < messages.size(); i++) {
            String m = messages.get(i).trim();
            if (m.length() < 5) continue;

            boolean isKey = (i == 0) || (i == messages.size() - 1) ||
                    matchesAny(m.toLowerCase(Locale.ROOT), "reunion", "confirm", "hora", "pago", "acuerdo", "urgente", "dirección");

            if (isKey && keyPointsFound < 3) {
                sb.append(" - ").append(m).append("\n");
                keyPointsFound++;
            }
        }

        if (keyPointsFound == 0 && !messages.isEmpty()) {
            sb.append(" - Último estado: ").append(messages.get(messages.size() - 1));
        }

        return sb.toString().trim();
    }

    public String translateOffline(String text) {
        if (text == null) return "";
        String clean = text.toLowerCase(Locale.ROOT).trim();

        if (translationMapEsEn.containsKey(clean)) {
            return "[EN] " + translationMapEsEn.get(clean);
        }
        if (translationMapEnEs.containsKey(clean)) {
            return "[ES] " + translationMapEnEs.get(clean);
        }

        for (Map.Entry<String, String> entry : translationMapEsEn.entrySet()) {
            if (clean.contains(entry.getKey())) {
                return "[EN Traducido]: " + clean.replace(entry.getKey(), entry.getValue());
            }
        }
        for (Map.Entry<String, String> entry : translationMapEnEs.entrySet()) {
            if (clean.contains(entry.getKey())) {
                return "[ES Traducido]: " + clean.replace(entry.getKey(), entry.getValue());
            }
        }

        return "Traducción offline disponible para frases comunes de mensajería y negocios.";
    }
    private String removeAccents(String input) {
        if (input == null) return null;
        return java.text.Normalizer.normalize(input, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
    }
}
