package fr.reivaxy.kinetix;

import java.text.Normalizer;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Convierte una frase reconocida por voz en una orden para la mano KinetiX.
 *
 * Versión modificada para el aula (español), basada en HandHandler.translateMessage()
 * del proyecto original de reivaxy (https://github.com/reivaxy/kinetix, CC BY-NC-SA 4.0).
 *
 * Funcionamiento:
 *  1. La frase se pasa a minúsculas y se separa en palabras.
 *  2. Se busca la ÚLTIMA palabra de activación ("position", "posición" o "posicion").
 *  3. Se prueban primero las DOS palabras siguientes (p. ej. "pinza cerrada")
 *     y, si no corresponden a ninguna orden, solo la siguiente (p. ej. "abre").
 *  4. Se devuelve la orden que entiende el firmware ("five", "fist"...) o null.
 *
 * Esta clase no usa nada de Android, así que se puede probar con JUnit en el ordenador.
 */
public final class VoiceCommandParser {

    /** Palabras que hay que decir antes de la orden. */
    static final Set<String> WAKE_WORDS;

    /** Palabra(s) reconocida(s) → orden del firmware. */
    static final Map<String, String> COMMANDS;

    static {
        Set<String> wake = new HashSet<>();
        wake.add("position");   // original (inglés y francés)
        wake.add("posición");   // español
        wake.add("posicion");   // español sin tilde, por si el reconocedor la omite
        WAKE_WORDS = Collections.unmodifiableSet(wake);

        Map<String, String> m = new HashMap<>();

        // ---- Palabras del proyecto original (inglés y francés), sin cambios ----
        put(m, "one", "1", "un", "one", "pointé", "pointée", "pointe", "pointer", "montrer",
                "show", "clavier", "pointing", "point", "keyboard");
        put(m, "two", "2", "deux", "victoire", "de", "to", "too", "two", "victory");
        put(m, "three", "3", "trois", "three");
        put(m, "four", "4", "quatre", "for", "four");
        put(m, "ok", "okay", "ok");
        put(m, "five", "open", "opened", "ouvre", "ouvrir", "ouvert", "ouverte", "five", "cinq", "5");
        put(m, "fist", "fermer", "ferme", "fermé", "fermée", "close", "closed", "clothe", "fist", "clothes");
        put(m, "scratch", "scratch", "gratte", "gratter", "gratté");
        put(m, "openPinch", "pinch", "open pinch", "opened pinch", "pince ouverte");
        put(m, "closePinch", "close pinch", "closed pinch", "pince fermée", "pince fermer");
        put(m, "come", "come here", "come", "viens", "viens ici", "venez", "venez ici");
        put(m, "rock", "rock");
        put(m, "love", "love");
        put(m, "demo", "demo", "démo", "demonstration", "démonstration");
        // ELIMINADO a propósito: "finger", "the finger", "doigt", "doigt d'honneur" → "fu"
        // (gesto ofensivo). Ninguna palabra lleva ya a esa orden.

        // ---- Palabras añadidas en español ----
        put(m, "one", "uno", "una", "señala", "señalar", "apunta", "apuntar");
        put(m, "two", "dos", "victoria");
        put(m, "three", "tres");
        put(m, "four", "cuatro");
        put(m, "ok", "vale", "okey");
        put(m, "five", "abre", "abrir", "abierta", "abierto", "cinco");
        put(m, "fist", "cierra", "cerrar", "cerrada", "cerrado", "puño");
        put(m, "scratch", "rasca", "rascar");
        put(m, "openPinch", "pinza", "pinza abierta", "abre pinza");
        put(m, "closePinch", "pinza cerrada", "cierra pinza");
        put(m, "come", "ven", "ven aquí", "ven aqui", "venid");
        put(m, "rock", "cuernos");
        put(m, "love", "te quiero", "amor");
        put(m, "demo", "demostración", "demostracion");
        put(m, "idle", "reposo", "descanso"); // "idle" existe en el firmware (HandMovementFactory)

        COMMANDS = Collections.unmodifiableMap(m);
    }

    private static void put(Map<String, String> m, String command, String... words) {
        for (String w : words) {
            m.put(w, command);
        }
    }

    private VoiceCommandParser() {
    }

    /** Resultado del análisis: palabras usadas y orden obtenida (puede ser null). */
    public static final class Result {
        public final String words;
        public final String command;

        Result(String words, String command) {
            this.words = words;
            this.command = command;
        }
    }

    /** Pasa a minúsculas y unifica la forma de las tildes (á = a + ´). */
    static String normalize(String text) {
        if (text == null) {
            return "";
        }
        return Normalizer.normalize(text, Normalizer.Form.NFC).toLowerCase(Locale.ROOT).trim();
    }

    /** Traduce una o dos palabras ya normalizadas. Devuelve null si no es una orden. */
    public static String translate(String words) {
        if (words == null) {
            return null;
        }
        return COMMANDS.get(normalize(words));
    }

    /**
     * Analiza una frase completa, p. ej. "posición abre" o "position close pinch".
     * Devuelve null si no hay palabra de activación seguida de otra palabra.
     */
    public static Result parse(String message) {
        String text = normalize(message);
        if (text.isEmpty()) {
            return null;
        }
        // Separar en palabras: letras (con tildes y ñ), números y apóstrofo.
        String[] tokens = text.split("[^\\p{L}\\p{N}']+");

        int wakeIndex = -1;
        for (int i = 0; i < tokens.length; i++) {
            if (WAKE_WORDS.contains(tokens[i])) {
                wakeIndex = i;
            }
        }
        if (wakeIndex < 0 || wakeIndex + 1 >= tokens.length || tokens[wakeIndex + 1].isEmpty()) {
            return null;
        }

        String first = tokens[wakeIndex + 1];
        if (wakeIndex + 2 < tokens.length && !tokens[wakeIndex + 2].isEmpty()) {
            String two = first + " " + tokens[wakeIndex + 2];
            String command = COMMANDS.get(two);
            if (command != null) {
                return new Result(two, command);
            }
        }
        return new Result(first, COMMANDS.get(first));
    }

    /** true si la frase pide conectar con la mano ("connect" o "conecta/conectar"). */
    public static boolean isConnectRequest(String message) {
        String text = normalize(message);
        return text.startsWith("connect") || text.startsWith("conecta");
    }
}
