package combat;

import util.Grapchics;

import java.awt.Color;

public final class BattlePause {
    
    private BattlePause(){
    }
    
    public static void desenhaMenuPause(boolean confirmarSaída){
        Grapchics.limpaTela();
		
		Grapchics.desenhaCentroTTF("Jogo pausado", 1, Grapchics.BRANCO_CLARO);
		
		Grapchics.desenhaCentro("____________________", 8, Grapchics.PRETO_CLARO);
		
		if (confirmarSaída){
			Grapchics.desenhaCentroTTF("ESC: Sair do combate", 10, Grapchics.BRANCO_CLARO);
		}else{
			Grapchics.desenhaCentroTTF("ESC: Sair do combate", 10, Grapchics.PRETO_CLARO);
		}
		
		Grapchics.desenhaCentroTTF("Enter: Voltar", 12, Grapchics.BRANCO_CLARO);
		Grapchics.desenhaCentroTTF("Shift: Reiniciar", 14, Grapchics.BRANCO_CLARO);
		Grapchics.desenhaCentro("____________________", 16, Grapchics.PRETO_CLARO);
		
        Grapchics.atualizarTela();
    }
    
	//===
}