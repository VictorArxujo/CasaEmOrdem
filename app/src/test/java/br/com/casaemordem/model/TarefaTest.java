package br.com.casaemordem.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import br.com.casaemordem.util.Datas;

/** Testes das regras que decidem o que entra no painel do dia. */
public class TarefaTest {

    private static final long UM_DIA = 24L * 60L * 60L * 1000L;

    private Tarefa tarefaFeitaHa(Frequencia frequencia, int dias) {
        Tarefa tarefa = new Tarefa("Tarefa", "Cozinha", frequencia);
        tarefa.setUltimaExecucao(Datas.hoje() - dias * UM_DIA);
        return tarefa;
    }

    private Tarefa tarefaNuncaFeita(Frequencia frequencia) {
        return new Tarefa("Tarefa", "Cozinha", frequencia);
    }

    @Test
    public void tarefaNuncaFeitaEstaSemprePendente() {
        for (Frequencia frequencia : Frequencia.values()) {
            assertTrue(frequencia.name(), tarefaNuncaFeita(frequencia).estaPendente());
            assertFalse(frequencia.name(), tarefaNuncaFeita(frequencia).estaAtrasada());
        }
    }

    @Test
    public void tarefaPontualSaiDoPainelDepoisDeConcluida() {
        assertFalse(tarefaFeitaHa(Frequencia.PONTUAL, 0).estaPendente());
        assertFalse(tarefaFeitaHa(Frequencia.PONTUAL, 30).estaPendente());
        assertTrue(tarefaFeitaHa(Frequencia.PONTUAL, 0).foiConcluidaHoje());
    }

    @Test
    public void tarefaDiariaVoltaNoDiaSeguinte() {
        assertFalse(tarefaFeitaHa(Frequencia.DIARIA, 0).estaPendente());
        assertTrue(tarefaFeitaHa(Frequencia.DIARIA, 1).estaPendente());
        assertFalse(tarefaFeitaHa(Frequencia.DIARIA, 1).estaAtrasada());
        assertTrue(tarefaFeitaHa(Frequencia.DIARIA, 3).estaAtrasada());
    }

    @Test
    public void tarefaRecorrenteVencePrecisamenteNoIntervalo() {
        assertFalse(tarefaFeitaHa(Frequencia.SEMANAL, 6).estaPendente());
        assertTrue(tarefaFeitaHa(Frequencia.SEMANAL, 7).estaPendente());
        assertFalse(tarefaFeitaHa(Frequencia.SEMANAL, 7).estaAtrasada());
        assertTrue(tarefaFeitaHa(Frequencia.SEMANAL, 8).estaAtrasada());

        assertFalse(tarefaFeitaHa(Frequencia.QUINZENAL, 14).estaPendente());
        assertTrue(tarefaFeitaHa(Frequencia.QUINZENAL, 15).estaPendente());

        assertFalse(tarefaFeitaHa(Frequencia.MENSAL, 29).estaPendente());
        assertTrue(tarefaFeitaHa(Frequencia.MENSAL, 30).estaPendente());
    }

    @Test
    public void diasDesdeUltimaExecucaoEhNegativoQuandoNuncaFeita() {
        assertEquals(-1, tarefaNuncaFeita(Frequencia.SEMANAL).diasDesdeUltimaExecucao());
        assertEquals(4, tarefaFeitaHa(Frequencia.SEMANAL, 4).diasDesdeUltimaExecucao());
    }

    @Test
    public void frequenciaConverteRotulosENomes() {
        assertEquals(Frequencia.values().length, Frequencia.rotulos().length);
        assertEquals(Frequencia.SEMANAL, Frequencia.porRotulo("Semanal"));
        assertEquals(Frequencia.PONTUAL, Frequencia.porNome("VALOR_INEXISTENTE"));
        assertFalse(Frequencia.PONTUAL.isRecorrente());
        assertTrue(Frequencia.MENSAL.isRecorrente());
    }
}
