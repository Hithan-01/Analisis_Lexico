import java.io.*;
import java.nio.file.*;
import java.util.*;
public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        // Solicitar ruta del archivo
        System.out.print("Ingrese la ruta del archivo fuente: ");
        String ruta = scanner.nextLine().trim();

        // Leer archivo
        String contenido;
        try {
            contenido = new String(Files.readAllBytes(Paths.get(ruta)));
        } catch (IOException e) {
            System.out.println("Error: No se pudo leer el archivo '" + ruta + "'");
            System.out.println("Detalle: " + e.getMessage());
            return;
        }

        System.out.println("\n========================================");
        System.out.println("  ANALIZADOR LÉXICO");
        System.out.println("========================================");
        System.out.println("Archivo: " + ruta);
        System.out.println("Tamaño: " + contenido.length() + " caracteres\n");

        // Ejecutar análisis léxico
        Lexer lexer = new Lexer(contenido);
        lexer.analizar();

        // Mostrar errores si existen
        if (!lexer.getErrores().isEmpty()) {
            System.out.println("===== ERRORES ENCONTRADOS =====");
            for (String error : lexer.getErrores()) {
                System.out.println("  " + error);
            }
            System.out.println();
        }

        System.out.println("Total de tokens encontrados: " + lexer.getTokens().size());
        System.out.println("Total de errores: " + lexer.getErrores().size());
        System.out.println();

        // Menú interactivo
        boolean continuar = true;
        while (continuar) {
            System.out.println("===== MENÚ DE CONSULTA =====");
            System.out.println("1. Identificadores");
            System.out.println("2. Constantes Enteras");
            System.out.println("3. Constantes Hexadecimales");
            System.out.println("4. Constantes Reales");
            System.out.println("5. Cadenas");
            System.out.println("6. Operadores Aritméticos");
            System.out.println("7. Operadores Relacionales");
            System.out.println("8. Operadores Lógicos");
            System.out.println("9. Palabras Reservadas");
            System.out.println("10. Delimitadores");
            System.out.println("11. Asignaciones");
            System.out.println("12. Errores");
            System.out.println("13. Todos los tokens");
            System.out.println("0. Salir");
            System.out.print("\nOpción: ");

            String opcion = scanner.nextLine().trim();
            System.out.println();

            switch (opcion) {
                case "1":  mostrarPorTipo(lexer, TokenType.IDENTIFICADOR, "IDENTIFICADORES"); break;
                case "2":  mostrarPorTipo(lexer, TokenType.CONSTANTE_ENTERA, "CONSTANTES ENTERAS"); break;
                case "3":  mostrarPorTipo(lexer, TokenType.CONSTANTE_HEXADECIMAL, "CONSTANTES HEXADECIMALES"); break;
                case "4":  mostrarPorTipo(lexer, TokenType.CONSTANTE_REAL, "CONSTANTES REALES"); break;
                case "5":  mostrarPorTipo(lexer, TokenType.CADENA, "CADENAS"); break;
                case "6":  mostrarPorTipo(lexer, TokenType.OP_ARITMETICO, "OPERADORES ARITMÉTICOS"); break;
                case "7":  mostrarPorTipo(lexer, TokenType.OP_RELACIONAL, "OPERADORES RELACIONALES"); break;
                case "8":  mostrarPorTipo(lexer, TokenType.OP_LOGICO, "OPERADORES LÓGICOS"); break;
                case "9":  mostrarPorTipo(lexer, TokenType.RESERVADA, "PALABRAS RESERVADAS"); break;
                case "10": mostrarPorTipo(lexer, TokenType.DELIMITADOR, "DELIMITADORES"); break;
                case "11": mostrarPorTipo(lexer, TokenType.ASIGNACION, "ASIGNACIONES"); break;
                case "12": mostrarPorTipo(lexer, TokenType.ERROR, "ERRORES"); break;
                case "13": mostrarTodos(lexer); break;
                case "0":  continuar = false; break;
                default:   System.out.println("Opción no válida.\n"); break;
            }
        }

        System.out.println("Análisis finalizado.");
    }

    private static void mostrarPorTipo(Lexer lexer, TokenType tipo, String titulo) {
        List<Token> filtrados = lexer.getTokensPorTipo(tipo);
        System.out.println("===== " + titulo + " (" + filtrados.size() + ") =====");
        System.out.printf("%-25s %-30s %s%n", "TIPO", "LEXEMA", "LÍNEA");
        System.out.println("-".repeat(70));
        for (Token t : filtrados) {
            System.out.println(t);
        }
        System.out.println();
    }

    private static void mostrarTodos(Lexer lexer) {
        List<Token> todos = lexer.getTokens();
        System.out.println("===== TODOS LOS TOKENS (" + todos.size() + ") =====");
        System.out.printf("%-25s %-30s %s%n", "TIPO", "LEXEMA", "LÍNEA");
        System.out.println("-".repeat(70));
        for (Token t : todos) {
            System.out.println(t);
        }
        System.out.println();
    }
}
