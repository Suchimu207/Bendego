package combat.effects.strategies;

import bestiary.Monsters;
import bestiary.Skills;

import combat.BattleTurn;

import combat.effects.Effects;
import combat.effects.EffectsStrategy;

public class EffectsRemovePV implements EffectsStrategy {
    
    @Override
    public void aplicar(Monsters usuario, Monsters alvo, Skills habilidade, Effects efeito, BattleTurn turno){
        if (alvo == null || usuario == null || efeito == null) return;
        
        int remoçãoPorcentagem = efeito.getValor();
		if (remoçãoPorcentagem <= 0) return;
		
		int vidaAtual = alvo.getVidaAtualCombateMaxima();
		int vidaAtualCombate = alvo.getVidaAtualCombate();
        if (vidaAtualCombate <= 0) return;
		
		int remoçãoRealizada = (int) Math.ceil(vidaAtual * (remoçãoPorcentagem / 100.0));
		
		alvo.setVidaAtualCombate(Math.min(vidaAtual, vidaAtualCombate-remoçãoRealizada));
    }
    
    @Override
    public String getNome(){
        return "REMOVE_PV";
    }
    
	//===
}