import java.util.*;

public class Lexer {

    private String source;
    private int pos;
    private int linea;
    private List<Token> tokens;
    private List<String> errores;

    private static final Set<String> PALABRAS_RESERVADAS = new HashSet<>(Arrays.asList(
        "char", "int", "float", "if", "for", "while", "do", "return", "switch", "program"
    ));

    public Lexer(String source) {
        this.source = source;
        this.pos = 0;
        this.linea = 1;
        this.tokens = new ArrayList<>();
        this.errores = new ArrayList<>();
    }

    // ========== Utilidades de lectura ==========

    private char current() {
        return pos < source.length() ? source.charAt(pos) : '\0';
    }

    private char peek() {
        return (pos + 1) < source.length() ? source.charAt(pos + 1) : '\0';
    }

    private char advance() {
        char c = current();
        if (c == '\n') linea++;
        pos++;
        return c;
    }

    private boolean isEnd() {
        return pos >= source.length();
    }

    // ========== Análisis principal ==========

    public void analizar() {
        while (!isEnd()) {
            skipWhitespace();
            if (isEnd()) break;

            char c = current();

            // Comentarios
            if (c == '/' && peek() == '*') {
                skipComentarioBloque();
            } else if (c == '/' && peek() == '/') {
                skipComentarioLinea();
            }
            // Cadenas
            else if (c == '"') {
                leerCadena();
            }
            // Números (enteros, hex, reales)
            else if (Character.isDigit(c)) {
                leerNumero();
            }
            // Identificadores y palabras reservadas
            else if (Character.isLetter(c) || c == '_') {
                leerIdentificador();
            }
            // Operadores y delimitadores
            else {
                leerOperadorODelimitador();
            }
        }
    }

    // ========== Espacios en blanco ==========

    private void skipWhitespace() {
        while (!isEnd() && Character.isWhitespace(current())) {
            advance();
        }
    }

    // ========== Comentarios ==========

    private void skipComentarioBloque() {
        int lineaInicio = linea;
        advance(); // '/'
        advance(); // '*'
        int nivel = 1;

        while (!isEnd() && nivel > 0) {
            if (current() == '/' && peek() == '*') {
                advance(); advance();
                nivel++;
            } else if (current() == '*' && peek() == '/') {
                advance(); advance();
                nivel--;
            } else {
                advance();
            }
        }

        if (nivel > 0) {
            errores.add("Error: Comentario de bloque sin cerrar iniciado en línea " + lineaInicio);
        }
    }

    private void skipComentarioLinea() {
        advance(); // '/'
        advance(); // '/'
        while (!isEnd() && current() != '\n') {
            advance();
        }
    }

    // ========== Cadenas ==========

    private void leerCadena() {
        int lineaInicio = linea;
        advance(); // '"' de apertura
        StringBuilder sb = new StringBuilder();
        sb.append('"');

        while (!isEnd() && current() != '"' && current() != '\n') {
            sb.append(advance());
        }

        if (isEnd() || current() == '\n') {
            sb.append('"');
            errores.add("Error: Cadena sin cerrar en línea " + lineaInicio + " -> " + sb.toString());
            tokens.add(new Token(TokenType.ERROR, sb.toString(), lineaInicio));
        } else {
            advance(); // '"' de cierre
            sb.append('"');
            tokens.add(new Token(TokenType.CADENA, sb.toString(), lineaInicio));
        }
    }

    // ========== Números ==========

    private void leerNumero() {
        int lineaInicio = linea;
        StringBuilder sb = new StringBuilder();

        // Verificar hexadecimal: 0x...
        if (current() == '0' && (peek() == 'x' || peek() == 'X')) {
            sb.append(advance()); // '0'
            sb.append(advance()); // 'x'

            if (!isEnd() && isHexDigit(current())) {
                while (!isEnd() && isHexDigit(current())) {
                    sb.append(advance());
                }
                tokens.add(new Token(TokenType.CONSTANTE_HEXADECIMAL, sb.toString(), lineaInicio));
            } else {
                errores.add("Error: Constante hexadecimal inválida en línea " + lineaInicio + " -> " + sb.toString());
                tokens.add(new Token(TokenType.ERROR, sb.toString(), lineaInicio));
            }
            return;
        }

        // Leer parte entera
        while (!isEnd() && Character.isDigit(current())) {
            sb.append(advance());
        }

        boolean esReal = false;

        // Fracción opcional: .digitos
        if (!isEnd() && current() == '.' && Character.isDigit(peek())) {
            esReal = true;
            sb.append(advance()); // '.'
            while (!isEnd() && Character.isDigit(current())) {
                sb.append(advance());
            }
        }

        // Exponente opcional: E(+|-)digitos
        if (!isEnd() && (current() == 'E' || current() == 'e')) {
            esReal = true;
            sb.append(advance()); // 'E'
            if (!isEnd() && (current() == '+' || current() == '-')) {
                sb.append(advance());
            }
            if (!isEnd() && Character.isDigit(current())) {
                while (!isEnd() && Character.isDigit(current())) {
                    sb.append(advance());
                }
            } else {
                errores.add("Error: Exponente inválido en línea " + lineaInicio + " -> " + sb.toString());
                tokens.add(new Token(TokenType.ERROR, sb.toString(), lineaInicio));
                return;
            }
        }

        if (esReal) {
            tokens.add(new Token(TokenType.CONSTANTE_REAL, sb.toString(), lineaInicio));
        } else {
            tokens.add(new Token(TokenType.CONSTANTE_ENTERA, sb.toString(), lineaInicio));
        }
    }

    private boolean isHexDigit(char c) {
        return Character.isDigit(c) || (c >= 'a' && c <= 'f') || (c >= 'A' && c <= 'F');
    }

    // ========== Identificadores y palabras reservadas ==========

    private void leerIdentificador() {
        int lineaInicio = linea;
        StringBuilder sb = new StringBuilder();

        while (!isEnd() && (Character.isLetterOrDigit(current()) || current() == '_')) {
            sb.append(advance());
        }

        String texto = sb.toString();

        if (texto.length() > 80) {
            errores.add("Error: Identificador excede 80 caracteres en línea " + lineaInicio + " -> " + texto.substring(0, 20) + "...");
            tokens.add(new Token(TokenType.ERROR, texto, lineaInicio));
        } else if (PALABRAS_RESERVADAS.contains(texto)) {
            tokens.add(new Token(TokenType.RESERVADA, texto, lineaInicio));
        } else {
            tokens.add(new Token(TokenType.IDENTIFICADOR, texto, lineaInicio));
        }
    }

    // ========== Operadores y delimitadores ==========

    private void leerOperadorODelimitador() {
        int lineaInicio = linea;
        char c = current();

        switch (c) {
            // Operadores aritméticos
            case '+': case '-': case '*': case '%':
                tokens.add(new Token(TokenType.OP_ARITMETICO, String.valueOf(advance()), lineaInicio));
                break;

            case '/':
                tokens.add(new Token(TokenType.OP_ARITMETICO, String.valueOf(advance()), lineaInicio));
                break;

            // = o ==
            case '=':
                advance();
                if (!isEnd() && current() == '=') {
                    advance();
                    tokens.add(new Token(TokenType.OP_RELACIONAL, "==", lineaInicio));
                } else {
                    tokens.add(new Token(TokenType.ASIGNACION, "=", lineaInicio));
                }
                break;

            // ! o !=
            case '!':
                advance();
                if (!isEnd() && current() == '=') {
                    advance();
                    tokens.add(new Token(TokenType.OP_RELACIONAL, "!=", lineaInicio));
                } else {
                    errores.add("Error: Carácter inesperado '!' en línea " + lineaInicio);
                    tokens.add(new Token(TokenType.ERROR, "!", lineaInicio));
                }
                break;

            // < o <=
            case '<':
                advance();
                if (!isEnd() && current() == '=') {
                    advance();
                    tokens.add(new Token(TokenType.OP_RELACIONAL, "<=", lineaInicio));
                } else {
                    tokens.add(new Token(TokenType.OP_RELACIONAL, "<", lineaInicio));
                }
                break;

            // > o >=
            case '>':
                advance();
                if (!isEnd() && current() == '=') {
                    advance();
                    tokens.add(new Token(TokenType.OP_RELACIONAL, ">=", lineaInicio));
                } else {
                    tokens.add(new Token(TokenType.OP_RELACIONAL, ">", lineaInicio));
                }
                break;

            // ||
            case '|':
                advance();
                if (!isEnd() && current() == '|') {
                    advance();
                    tokens.add(new Token(TokenType.OP_LOGICO, "||", lineaInicio));
                } else {
                    errores.add("Error: Carácter inesperado '|' en línea " + lineaInicio);
                    tokens.add(new Token(TokenType.ERROR, "|", lineaInicio));
                }
                break;

            // &&
            case '&':
                advance();
                if (!isEnd() && current() == '&') {
                    advance();
                    tokens.add(new Token(TokenType.OP_LOGICO, "&&", lineaInicio));
                } else {
                    errores.add("Error: Carácter inesperado '&' en línea " + lineaInicio);
                    tokens.add(new Token(TokenType.ERROR, "&", lineaInicio));
                }
                break;

            // Delimitadores
            case '(': case ')': case '[': case ']':
            case '{': case '}': case ';': case ',':
                tokens.add(new Token(TokenType.DELIMITADOR, String.valueOf(advance()), lineaInicio));
                break;

            // Carácter no reconocido
            default:
                char err = advance();
                errores.add("Error: Carácter no reconocido '" + err + "' en línea " + lineaInicio);
                tokens.add(new Token(TokenType.ERROR, String.valueOf(err), lineaInicio));
                break;
        }
    }

    // ========== Getters ==========

    public List<Token> getTokens() { return tokens; }
    public List<String> getErrores() { return errores; }

    public List<Token> getTokensPorTipo(TokenType tipo) {
        List<Token> filtrados = new ArrayList<>();
        for (Token t : tokens) {
            if (t.getType() == tipo) filtrados.add(t);
        }
        return filtrados;
    }
}
