package cabenobolso.model;

/**
 * Utilitário para valores em reais. Todo o sistema trabalha com centavos
 * inteiros (long), o que evita erros de arredondamento de double.
 */
public final class Dinheiro {

    private Dinheiro() {
    }

    /**
     * Converte texto como "70,00", "70.5", "R$ 1.250,90" ou "-5" em centavos.
     * Não decide se o sinal é aceitável; isso é regra de cada campo do modelo.
     */
    public static long parse(String texto, String campo) throws ValidacaoException {
        if (texto == null || texto.trim().isEmpty()) {
            throw new ValidacaoException("O campo \"" + campo + "\" não pode ficar vazio.");
        }
        String t = texto.trim().replace("R$", "").replace(" ", "");
        if (t.contains(",")) {
            t = t.replace(".", "").replace(",", ".");
        }
        if (!t.matches("-?\\d{1,12}(\\.\\d{1,2})?")) {
            throw new ValidacaoException("Valor inválido no campo \"" + campo + "\": "
                    + texto.trim() + ". Use o formato 70,00.");
        }
        boolean negativo = t.startsWith("-");
        if (negativo) {
            t = t.substring(1);
        }
        String[] partes = t.split("\\.");
        long centavos = Long.parseLong(partes[0]) * 100;
        if (partes.length == 2) {
            String dec = partes[1].length() == 1 ? partes[1] + "0" : partes[1];
            centavos += Long.parseLong(dec);
        }
        return negativo ? -centavos : centavos;
    }

    /** Formata centavos como "R$ 1.250,90". */
    public static String formatar(long centavos) {
        long abs = Math.abs(centavos);
        String reais = String.valueOf(abs / 100);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < reais.length(); i++) {
            if (i > 0 && (reais.length() - i) % 3 == 0) {
                sb.append('.');
            }
            sb.append(reais.charAt(i));
        }
        String cent = String.format("%02d", abs % 100);
        return (centavos < 0 ? "-" : "") + "R$ " + sb + "," + cent;
    }
}
