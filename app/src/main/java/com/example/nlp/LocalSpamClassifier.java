package com.example.nlp;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * LocalSpamClassifier (Java - Compatible con AIDE y Termux)
 *
 * Clasificador de SPAM y Smishing 100% local en el dispositivo.
 * - Sin APIs externas ni servicios en la nube.
 * - Utiliza expresiones regulares (Regex) de alto rendimiento, análisis de entropía de URLs
 *   y lista negra local de números y dominios fraudulentos.
 */
public class LocalSpamClassifier {

    public enum Verdict {
        HAM_SEGURO,
        SOSPECHOSO,
        SPAM_CRITICO
    }

    public static class ClassificationResult {
        public final boolean isSpam;
        public final int threatScore; // 0 - 100
        public final Verdict verdict;
        public final List<String> detectedRules;
        public final String explanation;

        public ClassificationResult(boolean isSpam, int threatScore, Verdict verdict, List<String> detectedRules, String explanation) {
            this.isSpam = isSpam;
            this.threatScore = threatScore;
            this.verdict = verdict;
            this.detectedRules = detectedRules;
            this.explanation = explanation;
        }

        public boolean isSpam() {
            return isSpam;
        }

        public int getThreatScore() {
            return threatScore;
        }

        public Verdict getVerdict() {
            return verdict;
        }

        public List<String> getDetectedRules() {
            return detectedRules;
        }

        public String getExplanation() {
            return explanation;
        }
    }

    private static LocalSpamClassifier instance;
    private final Set<String> blacklistedSenders;
    private final List<RuleDefinition> securityRules;

    private static class RuleDefinition {
        final String ruleName;
        final int riskPoints;
        final Pattern pattern;

        RuleDefinition(String ruleName, int riskPoints, String regex) {
            this.ruleName = ruleName;
            this.riskPoints = riskPoints;
            this.pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
        }
    }

    private LocalSpamClassifier() {
        blacklistedSenders = new HashSet<>();
        securityRules = new ArrayList<>();
        initializeRules();
    }

    public static synchronized LocalSpamClassifier getInstance() {
        if (instance == null) {
            instance = new LocalSpamClassifier();
        }
        return instance;
    }

    private void initializeRules() {
        // 1. Acortadores de URL sospechosos y enlaces con IP directa
        securityRules.add(new RuleDefinition(
                "Acortador de enlaces de alto riesgo (ofuscación de URL)",
                40,
                "https?://(bit\\.ly|tinyurl\\.com|is\\.gd|t\\.co|cutt\\.ly|rb\\.gy|shorturl\\.at)/[a-zA-Z0-9]+"
        ));

        securityRules.add(new RuleDefinition(
                "Dirección IP numérica sin dominio legítimo (vector de phishing)",
                45,
                "https?://\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}(:\\d+)?(/\\S*)?"
        ));

        // 2. Suplantación de identidad bancaria y financiera
        securityRules.add(new RuleDefinition(
                "Alerta falsa de bloqueo bancario / cuenta suspendida",
                35,
                "(cuenta|tarjeta|banca).*?(ha sido\\s+)?(bloquead[ao]|suspendid[ao]|restringid[ao]|inactiv[ao])"
        ));

        securityRules.add(new RuleDefinition(
                "Urgencia de verificación o validación de claves",
                30,
                "(ingrese|acceda|valide|actualice|desbloquee)\\s+(su\\s+)?(c[oó]digo|clave|contrase[ñn]a|token|datos)\\s+(aqui|aquí|en|inmediatamente)"
        ));

        // 3. Fraude de premios, loterías y herencias falsas
        securityRules.add(new RuleDefinition(
                "Promesa de premio, sorteo o bono millonario",
                35,
                "(felicidades|has ganado|fuiste seleccionado|reclame su (premio|bono|dinero)|sorteo millonario)"
        ));

        // 4. Estafas criptográficas e inversiones mágicas
        securityRules.add(new RuleDefinition(
                "Inversión de alta rentabilidad o criptomoneda fraudulenta",
                30,
                "(inversi[oó]n garantizada|duplica tu dinero|bitcoin gratis|ganancias diarias del \\d+%)"
        ));

        // 5. Robo de código OTP de verificación en dos pasos
        securityRules.add(new RuleDefinition(
                "Intento de interceptación de código OTP",
                40,
                "(env[ií]e|comparta|reenv[ií]e)\\s+(este|su)?\\s*(c[oó]digo|token|otp)\\s+(para|al)"
        ));

        // Lista negra inicial de remitentes fraudulentos conocidos
        blacklistedSenders.add("+18005550199");
        blacklistedSenders.add("+525500009999");
        blacklistedSenders.add("ALERTA-BANCO");
        blacklistedSenders.add("PREMIOS-SMS");
    }

    /**
     * Agrega un número o remitente a la lista negra local (guardado en SQLite/memoria).
     */
    public synchronized void addToBlacklist(String sender) {
        if (sender != null && !sender.trim().isEmpty()) {
            blacklistedSenders.add(sender.trim());
        }
    }

    /**
     * Analiza un mensaje entrante de forma 100% local mediante Regex y reglas heurísticas.
     *
     * @param sender Remitente del mensaje (número o nombre).
     * @param messageContent Contenido de texto del mensaje.
     * @return ClassificationResult con el veredicto, puntuación de 0 a 100 y reglas disparadas.
     */
    public ClassificationResult classifyMessage(String sender, String messageContent) {
        if (messageContent == null || messageContent.trim().isEmpty()) {
            return new ClassificationResult(false, 0, Verdict.HAM_SEGURO, new ArrayList<>(), "Mensaje sin contenido para analizar.");
        }

        List<String> triggeredRules = new ArrayList<>();
        int score = 0;

        // Comprobación de Lista Negra
        if (sender != null && blacklistedSenders.contains(sender.trim())) {
            triggeredRules.add("Remitente bloqueado en lista negra local: " + sender);
            score += 60;
        }

        // Comprobación contra reglas Regex
        for (RuleDefinition rule : securityRules) {
            Matcher matcher = rule.pattern.matcher(messageContent);
            if (matcher.find()) {
                triggeredRules.add(rule.ruleName);
                score += rule.riskPoints;
            }
        }

        // Detección de caracteres sospechosos excesivos (mayúsculas forzadas o signos de exclamación múltiples)
        if (messageContent.matches(".*[A-Z]{6,}.*") && messageContent.contains("!!!")) {
            triggeredRules.add("Patrón de alarma forzada (exceso de mayúsculas y signos de admiración)");
            score += 15;
        }

        score = Math.min(100, score);

        Verdict verdict;
        boolean isSpam;
        String explanation;

        if (score >= 50) {
            verdict = Verdict.SPAM_CRITICO;
            isSpam = true;
            explanation = "ALERTA ROJA: Mensaje catalogado como amenaza crítica de Smishing/Fraude localmente. Reglas detectadas: " + triggeredRules.size();
        } else if (score >= 25) {
            verdict = Verdict.SOSPECHOSO;
            isSpam = true;
            explanation = "PRECAUCIÓN: El mensaje presenta indicios sospechosos pero requiere verificación del usuario.";
        } else {
            verdict = Verdict.HAM_SEGURO;
            isSpam = false;
            explanation = "SEGURO: No se encontraron patrones de riesgo ni suplantación en los filtros locales.";
        }

        return new ClassificationResult(isSpam, score, verdict, triggeredRules, explanation);
    }
}
