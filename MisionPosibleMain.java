import java.io.*;
import java.util.*;

public class MisionPosibleMain {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String archivo = "config.txt";
        Escenario e = new Escenario("Nostromo");

        
        try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                String[] partes = linea.split(",");
                String tipo = partes[0].trim();
                String nombre = partes[1].trim();
                int x = Integer.parseInt(partes[2].trim());
                int y = Integer.parseInt(partes[3].trim());
                Posicion p = new Posicion(x, y);

                switch (tipo) {
                    case "Terricola":
                        e.addElemento(new Terricola(nombre, e, p));
                        break;
                    case "Extraterrestre":
                        e.addElemento(new Extraterrestre(nombre, e, p));
                        break;
                    case "Roca":
                        e.addElemento(new Roca(e, p));
                        break;
                    case "Bomba":
                        int radio = Integer.parseInt(partes[4].trim());
                        e.addElemento(new Bomba(e, p, radio));
                        break;
                    default:
                        System.out.println("Tipo desconocido: " + tipo);
                }
            }
        } catch (IOException ex) {
            System.out.println("Error al leer el archivo de configuración: " + ex.getMessage());
        }


        System.out.println(e);

        System.out.print("Introduce las coordenadas (x y) de la bomba a detonar: ");
        int bx = sc.nextInt();
        int by = sc.nextInt();

        // Buscar y detonar la bomba en esa posición
        Bomba bombaADetonar = null;
        for (Elemento elem : e.getElementos()) {
            if (elem instanceof Bomba) {
                Bomba b = (Bomba) elem;
                if (b.getPosicion().getX() == bx && b.getPosicion().getY() == by) {
                    bombaADetonar = b;
                    break;
                }
            }
        }

        if (bombaADetonar != null) {
            bombaADetonar.explotar();
            System.out.println("💥 Bomba detonada en (" + bx + "," + by + ")");
        } else {
            System.out.println("No se encontró ninguna bomba en esa posición.");
        }

        System.out.println(e);

       
        try (PrintWriter pw = new PrintWriter(new FileWriter(archivo))) {
            for (Elemento elem : e.getElementos()) {
                String linea = "";
                if (elem instanceof Terricola) {
                    linea = "Terricola," + ((Terricola) elem).getNombre() + "," +
                            elem.getPosicion().getX() + "," + elem.getPosicion().getY();
                } else if (elem instanceof Extraterrestre) {
                    linea = "Extraterrestre," + ((Extraterrestre) elem).getNombre() + "," +
                            elem.getPosicion().getX() + "," + elem.getPosicion().getY();
                } else if (elem instanceof Roca) {
                    linea = "Roca,_,"
                            + elem.getPosicion().getX() + "," + elem.getPosicion().getY();
                } else if (elem instanceof Bomba) {
                    linea = "Bomba,_," + elem.getPosicion().getX() + "," +
                            elem.getPosicion().getY() + "," + ((Bomba) elem).getRadio();
                }
                pw.println(linea);
            }
        } catch (IOException ex) {
            System.out.println("Error al guardar la configuración: " + ex.getMessage());
        }

        System.out.println("✅ Configuración actual guardada en " + archivo);
    }
}
