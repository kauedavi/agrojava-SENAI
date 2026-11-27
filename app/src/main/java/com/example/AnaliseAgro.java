package com.example;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class AnaliseAgro {

    public static double calcularTotalChuvas(double[] chuvasSemana) {
        double total = 0;
        for (int i = 0; i < chuvasSemana.length; i++) {
            total += chuvasSemana[i];
        }
        return total;
    }

    public static double calcularMediaChuvas(double total, int quantidadeDias) {
        if (quantidadeDias <= 0) {
            return 0;
        }
        return total / quantidadeDias;
    }

    public static int buscarIndiceMaiorChuva(double[] chuvasSemana) {
        int indiceMaior = 0;
        for (int i = 1; i < chuvasSemana.length; i++) {
            if (chuvasSemana[i] > chuvasSemana[indiceMaior]) {
                indiceMaior = i;
            }
        }
        return indiceMaior;
    }

    public static String montarLinhaCsvChuva(String dataSemana, double[] chuvas, double media, double total) {
        StringBuilder linha = new StringBuilder();
        linha.append(dataSemana).append(",");
        for (int i = 0; i < chuvas.length; i++) {
            linha.append(String.format(Locale.US, "%.1f", chuvas[i])).append(",");
        }
        linha.append(String.format(Locale.US, "%.1f", media)).append(",");
        linha.append(String.format(Locale.US, "%.1f", total));
        return linha.toString();
    }

    public static String obterResumoSemanaMaisChuvosa(String[] registros) {
        String semanaMaisChuvosa = "";
        double maiorTotal = -1;

        try {
            for (int i = 0; i < registros.length; i++) {
                String[] colunas = registros[i].split(",");
                if (colunas.length >= 10) {
                    double totalSemana = Double.parseDouble(colunas[9].trim());
                    if (totalSemana > maiorTotal) {
                        maiorTotal = totalSemana;
                        semanaMaisChuvosa = colunas[0].trim();
                    }
                }
            }

            if (maiorTotal >= 0) {
                return "Semana mais chuvosa: " + semanaMaisChuvosa + "\n"
                        + String.format(Locale.US, "Total: %.1f mm", maiorTotal);
            }
            return "Nenhum registro válido encontrado.";
        } catch (NumberFormatException erro) {
            return "Erro ao processar semana mais chuvosa: " + erro.getMessage();
        }
    }

    public static String montarResumoDashboard(String[] registros) {
        int qtdSemanas = 0;
        double volumeAcumulado = 0;
        double maiorChuva = -1;
        double menorChuva = Double.MAX_VALUE;
        String semanaMaior = "";
        String semanaMenor = "";

        try {
            for (int i = 0; i < registros.length; i++) {
                String[] colunas = registros[i].split(",");
                if (colunas.length >= 10) {
                    String dataSemana = colunas[0].trim();
                    double totalSemana = Double.parseDouble(colunas[9].trim());

                    qtdSemanas++;
                    volumeAcumulado += totalSemana;

                    if (totalSemana > maiorChuva) {
                        maiorChuva = totalSemana;
                        semanaMaior = dataSemana;
                    }
                    if (totalSemana < menorChuva) {
                        menorChuva = totalSemana;
                        semanaMenor = dataSemana;
                    }
                }
            }

            if (qtdSemanas > 0) {
                double mediaGeral = volumeAcumulado / qtdSemanas;
                StringBuilder sb = new StringBuilder();
                sb.append("Semanas cadastradas: ").append(qtdSemanas).append("\n");
                sb.append(String.format(Locale.US, "Volume acumulado: %.1f mm%n", volumeAcumulado));
                sb.append(String.format(Locale.US, "Maior chuva: %.1f mm (%s)%n", maiorChuva, semanaMaior));
                sb.append(String.format(Locale.US, "Menor chuva: %.1f mm (%s)%n", menorChuva, semanaMenor));
                sb.append(String.format(Locale.US, "Média geral: %.1f mm", mediaGeral));
                return sb.toString();
            }
            return "Nenhum registro cadastrado.";
        } catch (NumberFormatException erro) {
            return "Erro ao gerar dashboard climático: " + erro.getMessage();
        }
    }

    public static String gerarCodigoTalhao(int linha, int coluna) {
        char letraLinha = (char) ('A' + linha);
        return letraLinha + String.valueOf(coluna + 1);
    }

    public static String classificarUmidade(int umidade) {
        if (umidade < 20) {
            return "Crítico";
        } else if (umidade <= 30) {
            return "Atenção";
        } else {
            return "Adequado";
        }
    }

    public static String montarListaAlertasIrrigacao(int[][] umidadeTalhoes) {
        StringBuilder sb = new StringBuilder();
        int totalAlertas = 0;

        for (int linha = 0; linha < umidadeTalhoes.length; linha++) {
            for (int coluna = 0; coluna < umidadeTalhoes[linha].length; coluna++) {
                int umidade = umidadeTalhoes[linha][coluna];
                String status = classificarUmidade(umidade);
                if (status.equals("Crítico") || status.equals("Atenção")) {
                    String codigoTalhao = gerarCodigoTalhao(linha, coluna);
                    sb.append(codigoTalhao).append(" - ").append(status)
                      .append(" (").append(umidade).append("%)\n");
                    totalAlertas++;
                }
            }
        }

        sb.append("Total de alertas: ").append(totalAlertas).append("\n");
        return sb.toString();
    }

    public static String montarTextoRelatorioGerencial(int[][] umidadeTalhoes) {
        int somaUmidade = 0;
        int totalTalhoes = 16;
        int talhoesAdequados = 0;
        int talhoesCriticos = 0;
        int talhoesComIrrigacao = 0;

        int menorUmidade = Integer.MAX_VALUE;
        int maiorUmidade = Integer.MIN_VALUE;
        String talhaoMaisSeco = "";
        String talhaoMaisUmido = "";

        for (int linha = 0; linha < umidadeTalhoes.length; linha++) {
            for (int coluna = 0; coluna < umidadeTalhoes[linha].length; coluna++) {
                int umidade = umidadeTalhoes[linha][coluna];
                String codigoTalhao = gerarCodigoTalhao(linha, coluna);
                String status = classificarUmidade(umidade);

                somaUmidade += umidade;

                if (status.equals("Adequado")) {
                    talhoesAdequados++;
                } else {
                    talhoesComIrrigacao++;
                    if (status.equals("Crítico")) {
                        talhoesCriticos++;
                    }
                }

                if (umidade < menorUmidade) {
                    menorUmidade = umidade;
                    talhaoMaisSeco = codigoTalhao + "-" + umidade + "%";
                }
                if (umidade > maiorUmidade) {
                    maiorUmidade = umidade;
                    talhaoMaisUmido = codigoTalhao + "-" + umidade + "%";
                }
            }
        }

        int mediaGeral = somaUmidade / totalTalhoes;
        int percentualIrrigacao = (talhoesComIrrigacao * 100) / totalTalhoes;
        String dataAtual = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

        StringBuilder sb = new StringBuilder();
        sb.append("===== RELATORIO DA FAZENDA =====\n");
        sb.append("Data: ").append(dataAtual).append("\n");
        sb.append("Media Geral: ").append(mediaGeral).append("%\n");
        sb.append("Talhoes Criticos: ").append(talhoesCriticos).append("\n");
        sb.append("Talhoes Adequados: ").append(talhoesAdequados).append("\n");
        sb.append("Necessidade de Irrigacao: ").append(percentualIrrigacao).append("%\n");
        sb.append("Talhao mais seco: ").append(talhaoMaisSeco).append("\n");
        sb.append("Talhao mais umido: ").append(talhaoMaisUmido).append("\n");

        return sb.toString();
    }
}