package xml;

import modelo.Jugador;
import org.w3c.dom.*;
import javax.xml.parsers.*;
import java.io.File;
import java.util.ArrayList;

public class LectorXML {

    public static ArrayList<Jugador> leerJugadores(String ruta) {
        ArrayList<Jugador> lista = new ArrayList<>();

        try {
            DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
            DocumentBuilder b = f.newDocumentBuilder();
            Document doc = b.parse(new File(ruta));

            NodeList jugadores = doc.getElementsByTagName("jugador");

            for (int i = 0; i < jugadores.getLength(); i++) {
                Element j = (Element) jugadores.item(i);

                String nombre = j.getElementsByTagName("nombre").item(0).getTextContent();
                int dorsal = Integer.parseInt(j.getElementsByTagName("dorsal").item(0).getTextContent());
                String demarcacion = j.getElementsByTagName("demarcacion").item(0).getTextContent();
                String nacimiento = j.getElementsByTagName("nacimiento").item(0).getTextContent();

                lista.add(new Jugador(nombre, dorsal, demarcacion, nacimiento));
            }

        } catch (Exception e) {
            System.out.println("Error XML: " + e.getMessage());
        }

        return lista;
    }
}
