
	import javax.sound.sampled.*;
	import java.io.File;

	public class audio {

	    public static void reproducirSonido(String ruta) {
	        try {
	            AudioInputStream audio = AudioSystem.getAudioInputStream(new File(ruta));
	            Clip clip = AudioSystem.getClip();
	            clip.open(audio);
	            clip.start();
	        } catch (Exception e) {
	            System.out.println("Error al reproducir el sonido: " + e.getMessage());
	        }
	    }

	    public static void main(String[] args) throws InterruptedException {

	        System.out.println("🌊 Iniciando batalla naval...");

	        // Sonido ambiente del mar
	        reproducirSonido("ambiente.wav");
	        Thread.sleep(3000);

	        // Sonido del agua
	        reproducirSonido("agua.wav");
	        Thread.sleep(2000);

	        // Explosión de un disparo
	        System.out.println("💥 ¡Impacto!");
	        reproducirSonido("explosion.wav");
	        Thread.sleep(3000);

	        // Resultado de la batalla
	        boolean victoria = true;

	        if (victoria) {
	            System.out.println("🏆 ¡Victoria!");
	            reproducirSonido("victoria.wav");
	        } else {
	            System.out.println("☠️ Derrota...");
	            reproducirSonido("derrota.wav");
	        }
	    }
	}