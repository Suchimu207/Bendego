package util.commands;

import bestiary.*;
import combat.*;
import combat.effects.*;
import combat.effects.strategies.*;
import main.Terminal;

import java.util.List;

public class BattleCommand implements Command {
    private Battle batalhaAtual;
	private Monsters[] aliados;
	private List<Monsters> inimigos;
	
    public BattleCommand() {}
    
    @Override
    public void executar(String[] args) throws Exception {
        if (args.length < 1){
            System.out.println("\n"+getUso());
            return;
        }
		
		if (Terminal.getEstadoAtual() instanceof Battle){
			batalhaAtual = (Battle) Terminal.getEstadoAtual();
			aliados = batalhaAtual.getMonstrosAliados();
			inimigos = batalhaAtual.getMonstrosInimigos().getMonstros();
		}else{
			System.out.println(">>Você não está em uma batalha no momento.");
			batalhaAtual = null;
			return;
		}			
		
        String subcomando = args[0];
        
        switch (subcomando){
			case "listUnit":
				if (args.length < 2){
                    System.out.println("Uso: battle listUnit <id_Campo>");
                    return;
                }
				int id = Integer.parseInt(args[1]);
				
				Monsters alvo = resolverId(id);
				
				if (alvo != null){
					if (id <= 3) listarMonstro(alvo, true);
					if (id >= 4) listarMonstro(alvo, false);
				}
			break;

            case "applyStatus":
				if (args.length < 4){
                    System.out.println("Uso: battle applyStatus <id_Campo> <id_Status> <duração>");
                    return;
                }
				
				id = Integer.parseInt(args[1]);
				int idStatus = Integer.parseInt(args[2]);
				int duracao = Integer.parseInt(args[3]);
				
				alvo = resolverId(id);
				
				Effects efeitoStatus = new Effects("APPLY_STATUS", 1, idStatus, 100, duracao);
				
				EffectsStrategy estrategia = EffectsManager.getEfeito("APPLY_STATUS");
				if (alvo != null && estrategia != null){
					estrategia.aplicar(alvo, alvo, null, efeitoStatus, null);
					System.out.println(">>Status (ID:"+idStatus+") aplicado com sucesso ao monstro "+alvo.getNomeMonstro()+" por "+duracao+" turnos.");
				}
			break;
			
			case "activateSpecial":
				if (args.length < 2){
                    System.out.println("Uso: battle activateSpecial <id_Campo>");
                    return;
                }
				id = Integer.parseInt(args[1]);
				
				alvo = resolverId(id);
				if (alvo != null) alvo.carregarEspecialCompleto();
				System.out.println(">>Especial do "+alvo.getNomeMonstro()+" carregado com sucesso.");
			break;
        }
    }
    
    @Override
    public String getUso(){
        String uso = "Subcomandos: \n"+
        "listUnit <id_Campo> \n"+
        "applyStatus <id_Campo> <id_Status> <duração> \n"+
		"activateSpecial <id_Campo>";
        
        return uso;
    }
    
    @Override
    public String getDescricao(){
        return "Gerencia unidades e status em batalha.";
    }
    
	// ==================== MÉTODOS AUXILIARES ====================
	
	private Monsters resolverId(int id){
		Monsters alvo = null;
		
		if (this.aliados == null || id < 0 || this.inimigos == null || this.aliados.length <= 0 || this.inimigos.size() <= 0){
			System.out.println(">>Monstro (ID_CAMPO:"+id+") não encontrado.");
			return alvo;
		}
		
		switch (id){
			case 0:
			case 1: alvo = this.aliados[0]; break;
			case 2: alvo = this.aliados[1]; break;
			case 3: alvo = this.aliados[2]; break;
			case 4: alvo = this.inimigos.get(0); break;
			case 5: alvo = this.inimigos.get(1); break;
			case 6: alvo = this.inimigos.get(2); break;
		}
		return alvo;
	}
	
	private void listarMonstro(Monsters monstro, boolean isAliado){
		System.out.println("\n=== "+monstro.getNomeMonstro()+ " ===");
		
		System.out.println("ID: " + monstro.getIdMonstro());
		if (isAliado) System.out.println("Instance ID: "+ monstro.getInstanceId());
		
		System.out.println("\n[Vida]");
		System.out.println("Base: " + monstro.getVidaBase());
		System.out.println("Atual: " + monstro.getVidaAtual());
		System.out.println("Combate: " + monstro.getVidaAtualCombate()+"/"+monstro.getVidaAtualCombateMaxima());
		
		System.out.println("\n[Força]");
		System.out.println("Base: " + monstro.getForcaBase());
		System.out.println("Atual: " + monstro.getForcaAtual());
		System.out.println("Combate: " + monstro.getForcaAtualCombate());
		
		System.out.println("\n[Velocidade]");
		System.out.println("Base: " + monstro.getSpeedBase());
		System.out.println("Atual: " + monstro.getSpeedAtual());
		System.out.println("Combate: " + monstro.getSpeedAtualCombate());
		
		System.out.println("\n[Estamina]");
		System.out.println("Base: " + monstro.getEstaminaBase());
		System.out.println("Atual: " + monstro.getEstaminaAtual());
		System.out.println("Combate: " + monstro.getEstaminaAtualCombate());
		
		if (isAliado){
			System.out.println("\n[Especial e Modificadores]");
		}else{
			System.out.println("\n[Modificadores]");
		}
		
		if (isAliado) System.out.println("Barra Especial: " + monstro.getBarraEspecialAtual()+"/"+monstro.getBarraEspecialMaximo());
		System.out.println("Attuned (Harmonizado): "+monstro.getHarmonizado()+"%");
		System.out.println("Status Armor: " + monstro.getStatusArmor());
		System.out.println("Provocation Rate: " + monstro.getProvocationRate());
		System.out.println("Damage Bonus: " + monstro.getDamageBonus());
		System.out.println("Damage Reflection: " + monstro.getDamageReflection());
	}
	
    //===
}