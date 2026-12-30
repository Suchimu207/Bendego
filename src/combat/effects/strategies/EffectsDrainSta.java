package combat.effects.strategies;

import bestiary.Monsters;
import bestiary.Skills;

import combat.BattleTurn;

import combat.effects.Effects;
import combat.effects.EffectsStrategy;

public class EffectsDrainSta implements EffectsStrategy {
    
    @Override
    public void aplicar(Monsters usuario, Monsters alvo, Skills habilidade, Effects efeito, BattleTurn turno){
        if (alvo == null || usuario == null || habilidade == null || efeito == null) return;
        
        int remoçãoPorcentagem = efeito.getValor();
		if (remoçãoPorcentagem <= 0) return;
		
		int estaminaAtual = alvo.getEstaminaAtual();
		if (alvo.getEstaminaAtualCombate() <= 0 || estaminaAtual <= 0) return;
		
		int remoçãoRealizada = (int) Math.ceil(estaminaAtual * (remoçãoPorcentagem / 100.0));
		
		alvo.perderEstamina(remoçãoRealizada);
		usuario.ganharEstamina(remoçãoRealizada);
    }
    
    @Override
    public String getNome(){
        return "Drenar estamina";
    }
    
	//===
}