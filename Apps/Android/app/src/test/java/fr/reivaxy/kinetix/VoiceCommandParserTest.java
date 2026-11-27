package fr.reivaxy.kinetix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * Pruebas de VoiceCommandParser (versión del aula con español).
 * Se ejecutan en el ordenador, sin móvil: en Android Studio, clic derecho sobre
 * este archivo → Run 'VoiceCommandParserTest'.
 */
public class VoiceCommandParserTest {

    private static String cmd(String frase) {
        VoiceCommandParser.Result r = VoiceCommandParser.parse(frase);
        return r == null ? null : r.command;
    }

    @Test
    public void ordenesEnEspanol() {
        assertEquals("five", cmd("posición abre"));
        assertEquals("five", cmd("posición cinco"));
        assertEquals("fist", cmd("posición cierra"));
        assertEquals("fist", cmd("posición puño"));
        assertEquals("one", cmd("posición uno"));
        assertEquals("one", cmd("posición señala"));
        assertEquals("two", cmd("posición dos"));
        assertEquals("three", cmd("posición tres"));
        assertEquals("four", cmd("posición cuatro"));
        assertEquals("ok", cmd("posición vale"));
        assertEquals("scratch", cmd("posición rasca"));
        assertEquals("come", cmd("posición ven"));
        assertEquals("come", cmd("posición ven aquí"));
        assertEquals("rock", cmd("posición cuernos"));
        assertEquals("love", cmd("posición te quiero"));
        assertEquals("demo", cmd("posición demostración"));
        assertEquals("idle", cmd("posición reposo"));
    }

    @Test
    public void pinzas() {
        assertEquals("openPinch", cmd("posición pinza"));
        assertEquals("openPinch", cmd("posición pinza abierta"));
        assertEquals("closePinch", cmd("posición pinza cerrada"));
        assertEquals("closePinch", cmd("posición cierra pinza"));
        assertEquals("openPinch", cmd("posición abre pinza"));
    }

    @Test
    public void numerosEnCifra() {
        // El reconocedor a veces escribe la cifra en lugar de la palabra
        assertEquals("one", cmd("posición 1"));
        assertEquals("two", cmd("posición 2"));
        assertEquals("five", cmd("posición 5"));
    }

    @Test
    public void mayusculasTildesYVariantes() {
        assertEquals("five", cmd("Posición Abre"));
        assertEquals("five", cmd("POSICIÓN ABRE"));
        assertEquals("five", cmd("posicion abre"));          // sin tilde
        assertEquals("fist", cmd("posición cierra."));       // con punto
        assertEquals("fist", cmd("vale, posición cierra por favor"));
        // Tilde escrita como carácter separado (forma NFD)
        assertEquals("five", cmd("posición abre"));
    }

    @Test
    public void seUsaLaUltimaPalabraDeActivacion() {
        assertEquals("two", cmd("posición uno posición dos"));
    }

    @Test
    public void ordenesOriginalesSiguenFuncionando() {
        assertEquals("five", cmd("position open"));
        assertEquals("fist", cmd("position close"));
        assertEquals("four", cmd("position four"));
        assertEquals("come", cmd("position come here"));
        assertEquals("five", cmd("position ouvre"));
        assertEquals("fist", cmd("position fermée"));       // con tilde: el original no la reconocía
        assertEquals("closePinch", cmd("position close pinch")); // el original enviaba "fist"
        assertEquals("closePinch", cmd("position pince fermée"));
    }

    @Test
    public void gestoOfensivoEliminado() {
        assertNull(cmd("position finger"));
        assertNull(cmd("position the finger"));
        assertNull(cmd("position doigt"));
        assertNull(cmd("position doigt d'honneur"));
        assertNull(VoiceCommandParser.translate("fu"));
        assertFalse(VoiceCommandParser.COMMANDS.containsValue("fu"));
    }

    @Test
    public void sinPalabraDeActivacionNoHaceNada() {
        assertNull(VoiceCommandParser.parse("abre"));
        assertNull(VoiceCommandParser.parse("la mano cierra mal"));
        assertNull(VoiceCommandParser.parse("posición"));
        assertNull(VoiceCommandParser.parse(""));
        assertNull(VoiceCommandParser.parse(null));
        assertNull(VoiceCommandParser.parse("composición abre")); // no es la palabra exacta
    }

    @Test
    public void palabraDesconocidaDevuelveOrdenNula() {
        VoiceCommandParser.Result r = VoiceCommandParser.parse("posición plátano");
        assertEquals("plátano", r.words);
        assertNull(r.command);
    }

    @Test
    public void conectar() {
        assertTrue(VoiceCommandParser.isConnectRequest("connect"));
        assertTrue(VoiceCommandParser.isConnectRequest("conecta"));
        assertTrue(VoiceCommandParser.isConnectRequest("Conectar la mano"));
        assertFalse(VoiceCommandParser.isConnectRequest("posición abre"));
    }

    @Test
    public void todasLasOrdenesExistenEnElFirmware() {
        // Órdenes que acepta el firmware ESP32 (HandMovementFactory::getByName y MessageProcessor)
        java.util.Set<String> firmware = new java.util.HashSet<>(java.util.Arrays.asList(
                "fist", "ok", "one", "two", "three", "four", "five", "closePinch", "openPinch",
                "idle", "pointing", "rock", "love", "scratch", "come", "demo", "calibration"));
        for (String c : VoiceCommandParser.COMMANDS.values()) {
            assertTrue("Orden desconocida para el firmware: " + c, firmware.contains(c));
        }
    }
}
