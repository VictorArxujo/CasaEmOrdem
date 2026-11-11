package br.com.casaemordem.util;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** Testes da comparação de datas em granularidade de dia. */
public class DatasTest {

    private static final long UM_DIA = 24L * 60L * 60L * 1000L;

    @Test
    public void mesmoDiaResultaEmZero() {
        assertEquals(0, Datas.diasEntre(Datas.hoje(), Datas.hoje()));
    }

    @Test
    public void contaOsDiasInteirosEntreDuasDatas() {
        assertEquals(10, Datas.diasEntre(Datas.hoje() - 10 * UM_DIA, Datas.hoje()));
    }

    @Test
    public void horarioNaoInfluenciaAContagem() {
        long ontemQuaseMeiaNoite = Datas.hoje() - UM_DIA + 23 * 60 * 60 * 1000L;
        assertEquals(1, Datas.diasEntre(ontemQuaseMeiaNoite, Datas.hoje()));
    }

    @Test
    public void inicioDoDiaZeraAsHoras() {
        long meioDia = Datas.hoje() + 12 * 60 * 60 * 1000L;
        assertEquals(Datas.hoje(), Datas.inicioDoDia(meioDia));
    }
}
