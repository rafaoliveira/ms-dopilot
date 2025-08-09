package com.impacta.dopilot.util;

/**
 * Classe utilitária para conversão de formatos de strings
 */
public class StringUtils {

    /**
     * Converte uma string de camelCase para snake_case
     * Ex: "dueDate" -> "due_date"
     *
     * @param camelCase String em formato camelCase
     * @return String em formato snake_case
     */
    public static String camelToSnake(String camelCase) {
        if (camelCase == null || camelCase.isEmpty()) {
            return camelCase;
        }

        StringBuilder snake = new StringBuilder();

        for (int i = 0; i < camelCase.length(); i++) {
            char c = camelCase.charAt(i);

            if (Character.isUpperCase(c)) {
                snake.append("_").append(Character.toLowerCase(c));
            } else {
                snake.append(c);
            }
        }

        return snake.toString();
    }
}
