import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.io.*;

public class FormatowanieTekstu extends JFrame {

    // Wieloliniowy edytor obsługujący formatowanie tekstu i style (JTextPane)
    private final JTextPane obszarFormatowany = new JTextPane();
    private final JButton przyciskPogrubienie = new JButton("Pogrubienie");
    private final JButton przyciskKursywa = new JButton("Kursywa");
    private final JButton przyciskCzerwony = new JButton("Czerwony");
    private final JButton przyciskNiebieski = new JButton("Niebieski");
    private final JButton przyciskCzarny = new JButton("Czarny");
    private final JButton przyciskWyczysc = new JButton("Wyczyść");
    private final JButton przyciskZapisz = new JButton("Zapisz");
    private final JButton przyciskWczytaj = new JButton("Wczytaj");
    // Plik tekstowy, do którego zapisywana będzie czysta treść bez stylów
    private static final String NAZWA_PLIKU = "dokument.txt";

    public FormatowanieTekstu() {
        setTitle("Edytor tekstu z formatowaniem");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(600, 450);
        setLocationRelativeTo(null);

        obszarFormatowany.setFont(new Font("Serif", Font.PLAIN, 14));

        JScrollPane panelPrzewijany = new JScrollPane(obszarFormatowany);
        panelPrzewijany.setBorder(BorderFactory.createTitledBorder("Obszar edycji"));

        JPanel pasekNarzedzi = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pasekNarzedzi.setBorder(BorderFactory.createTitledBorder("Formatowanie"));
        pasekNarzedzi.add(przyciskPogrubienie);
        pasekNarzedzi.add(przyciskKursywa);
        pasekNarzedzi.add(przyciskCzerwony);
        pasekNarzedzi.add(przyciskNiebieski);
        pasekNarzedzi.add(przyciskCzarny);

        JPanel panelPlikowy = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelPlikowy.add(przyciskWyczysc);
        panelPlikowy.add(przyciskZapisz);
        panelPlikowy.add(przyciskWczytaj);

        JPanel panelPolnocny = new JPanel(new BorderLayout());
        panelPolnocny.add(pasekNarzedzi, BorderLayout.NORTH);
        panelPolnocny.add(panelPlikowy, BorderLayout.SOUTH);

        setLayout(new BorderLayout());
        add(panelPolnocny, BorderLayout.NORTH);
        add(panelPrzewijany, BorderLayout.CENTER);

        przyciskPogrubienie.addActionListener(e -> zastosujStyl(true, false, null));
        przyciskKursywa.addActionListener(e -> zastosujStyl(false, true, null));
        przyciskCzerwony.addActionListener(e -> zastosujStyl(false, false, Color.RED));
        przyciskNiebieski.addActionListener(e -> zastosujStyl(false, false, Color.BLUE));
        przyciskCzarny.addActionListener(e -> zastosujStyl(false, false, Color.BLACK));
        przyciskWyczysc.addActionListener(e -> obszarFormatowany.setText(""));
        przyciskZapisz.addActionListener(e -> zapiszDoPliku());
        przyciskWczytaj.addActionListener(e -> wczytajZPliku());
    }

    // Zmienia atrybuty zaznaczonego tekstu (pogrubienie, kursywa, kolor) w StyledDocument
    private void zastosujStyl(boolean pogrubiony, boolean pochylony, Color kolor) {
        SimpleAttributeSet atrybuty = new SimpleAttributeSet();
        if (pogrubiony) {
            boolean aktualnePogrubienie = StyleConstants.isBold(obszarFormatowany.getCharacterAttributes());
            StyleConstants.setBold(atrybuty, !aktualnePogrubienie);
        }
        if (pochylony) {
            boolean aktualnePochylenie = StyleConstants.isItalic(obszarFormatowany.getCharacterAttributes());
            StyleConstants.setItalic(atrybuty, !aktualnePochylenie);
        }
        if (kolor != null) {
            StyleConstants.setForeground(atrybuty, kolor);
        }
        obszarFormatowany.setCharacterAttributes(atrybuty, false);
        obszarFormatowany.requestFocusInWindow();
    }

    // Zapisuje czysty tekst (bez formatowania) z JTextPane do pliku
    private void zapiszDoPliku() {
        try (BufferedWriter zapisywacz = new BufferedWriter(new FileWriter(NAZWA_PLIKU))) {
            zapisywacz.write(obszarFormatowany.getText());
            JOptionPane.showMessageDialog(this, "Zapisano do: " + NAZWA_PLIKU);
        } catch (IOException wyjatek) {
            JOptionPane.showMessageDialog(this, "Błąd zapisu: " + wyjatek.getMessage(),
                    "Błąd", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Wczytuje tekst z pliku i wstawia go do modelu StyledDocument edytora
    private void wczytajZPliku() {
        try (BufferedReader czytnik = new BufferedReader(new FileReader(NAZWA_PLIKU))) {
            StyledDocument dokument = obszarFormatowany.getStyledDocument();
            try {
                dokument.remove(0, dokument.getLength());
            } catch (BadLocationException wyjatek) {
                wyjatek.printStackTrace();
            }
            StringBuilder buforTekstu = new StringBuilder();
            String linia;
            while ((linia = czytnik.readLine()) != null) {
                buforTekstu.append(linia).append("\n");
            }
            try {
                dokument.insertString(0, buforTekstu.toString(), null);
            } catch (BadLocationException wyjatek) {
                wyjatek.printStackTrace();
            }
            obszarFormatowany.setCaretPosition(0);
        } catch (FileNotFoundException wyjatek) {
            JOptionPane.showMessageDialog(this, "Plik nie istnieje.",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException wyjatek) {
            JOptionPane.showMessageDialog(this, "Błąd odczytu: " + wyjatek.getMessage(),
                    "Błąd", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        // Standardowe utworzenie i pokazanie okna edytora tekstu
        FormatowanieTekstu przyklad = new FormatowanieTekstu();
        przyklad.setVisible(true);
    }
}