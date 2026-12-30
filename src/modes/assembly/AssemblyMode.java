package modes.assembly;

import main.Terminal;

import bestiary.*;
import combat.Battle;

import main.inventory.Inventory;
import main.Terminal;
import main.Player;
import main.Shop;

import manager.MonstersManager;
import manager.TroopManager;

import util.Audio;
import util.GameState;
import util.Grapchics;
import util.Input;
import util.description.TeamDescription;

import world.Maps;

import java.util.Collections;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import java.util.LinkedHashMap;
import java.util.Map;

import java.util.Random;

import java.awt.event.KeyEvent;

import java.awt.Color;

public class AssemblyMode implements GameState{
	private enum SubEstadosAssembleia{
		RECOMPENSA("Recompensa");
		
		private final String nome;
		
		SubEstadosAssembleia(String nome){
			this.nome = nome;
		}
		
		public String getSubEstadoNome(){
			return nome;
		}
	}
	
	private final Random random = new Random();
	
	private SubEstadosAssembleia subEstadoAtual;
	private Battle batalhaAtual;
	private boolean dificuldade;
	private boolean vitoria, bonusAliadosVivos;
	
	private int ganhoReputação;
	
    public AssemblyMode(){
		this.batalhaAtual = null;
		this.subEstadoAtual = null;
    }
	
	// ==================== ESTADO ====================
	
	@Override
	public void atualizaEstado(){
		verificarResultadoBatalha();
	}
	
	@Override
	public void desenhaEstado(){
		Grapchics.limpaTela();
		
		if (subEstadoAtual == null){
			desenhaEntrada();
		}else if (subEstadoAtual == SubEstadosAssembleia.RECOMPENSA){
			desenhaRecompensa();
		}
		
		Grapchics.atualizarTela();
	}
	
	@Override
    public void recebeComando(int tecla, Set<Integer> teclasPressionadas){
		switch (tecla){
			case KeyEvent.VK_A:
			case KeyEvent.VK_LEFT: teclaEsquerda(); break;
				
			case KeyEvent.VK_D:
			case KeyEvent.VK_RIGHT: teclaDireita(); break;
				
			case KeyEvent.VK_W:
			case KeyEvent.VK_UP: teclaCima(); break;
				
			case KeyEvent.VK_S:
			case KeyEvent.VK_DOWN: teclaBaixo(); break;
				
			case KeyEvent.VK_ENTER: teclaEnter(); break;
			case KeyEvent.VK_SHIFT: teclaShift(); break;
			case KeyEvent.VK_E: teclaInventário(); break;
			case KeyEvent.VK_ESCAPE: teclaEsc(); break;
		}
	}
	
	// ==================== TECLAS ====================
	
	private void teclaEsquerda(){
	}
	
	private void teclaDireita(){
	}
	
	private void teclaCima(){
		if (subEstadoAtual == null){
			Input.decrementarCursorY();
		}
	}
	
	private void teclaBaixo(){
		if (subEstadoAtual == null){
			Input.incrementarCursorY();
		}
	}
	
	private void teclaEnter(){
		if (this.batalhaAtual != null) return;

		if (subEstadoAtual == null){			
			if (Input.getCursorY() == 1){
				this.dificuldade = false;
			}
			if (Input.getCursorY() == 2){
				this.dificuldade = true;
			}
			
			Grapchics.limpaArtefatos();
			Troop tropaDesafio = gerarTropaDesafio(this.dificuldade);
			
			if (tropaDesafio != null){
				this.batalhaAtual = new Battle(tropaDesafio);
				
				Terminal.setEstadoAnterior(this);
				Terminal.mudarEstado(this.batalhaAtual);
			}
		}
		
		if (subEstadoAtual == SubEstadosAssembleia.RECOMPENSA){
			Player.aumentarReputação(ganhoReputação);		
			subEstadoAtual = null;
		}
	}
	
	private void teclaShift(){
	}
	
	private void teclaInventário(){
		if (subEstadoAtual == null){
			Grapchics.limpaArtefatos();
			Terminal.setEstadoAnterior(this);
			Terminal.mudarEstado(new Inventory());
		}
	}
	
	private void teclaEsc(){
		if (subEstadoAtual == null){
			Terminal.mudarEstado(new Maps());
		}
	}
	
	// ==================== DESENHO ====================
	
	private void desenhaEntrada(){
		int linhaAtual = 0;
		
		Color corPorta_1 = Input.getCursorY() == 1 ? Grapchics.BRANCO_CLARO : Grapchics.PRETO_CLARO;
		Color corPorta_2 = Input.getCursorY() == 2 ? Grapchics.BRANCO_CLARO : Grapchics.PRETO_CLARO;
		
		Grapchics.desenhaCentroTTF("Assembleia - Entrada", linhaAtual++, Grapchics.BRANCO_CLARO);
		Grapchics.desenhaTTF("ESC: Sair", 0, linhaAtual++, Grapchics.PRETO_CLARO);
		Grapchics.desenhaTTF("E: Abrir inventário", 0, linhaAtual++, Grapchics.PRETO_CLARO);
		Grapchics.desenhaTTF("Enter: Aceitar desafio", 0, linhaAtual++, Grapchics.PRETO_CLARO);
		
		Grapchics.desenhaTela("____________________", 0, linhaAtual++, Grapchics.PRETO_CLARO);
		Grapchics.desenhaTTF("Reputação atual: "+Player.getReputaçãoAtual(), 0, linhaAtual++, Grapchics.BRANCO_CLARO);
		Grapchics.desenhaTela("____________________", 0, linhaAtual++, Grapchics.PRETO_CLARO);
		linhaAtual+=5;
		
		Grapchics.desenhaTela(" (^-^)", 0, linhaAtual++, Grapchics.BRANCO_CLARO);
		Grapchics.desenhaTela((char)47, 2, linhaAtual, Grapchics.BRANCO_CLARO);
		Grapchics.desenhaTela((char)179, 3, linhaAtual, Grapchics.BRANCO_CLARO);
		Grapchics.desenhaTela((char)92, 4, linhaAtual, Grapchics.BRANCO_CLARO);
		linhaAtual++;
		
		Grapchics.desenhaTela("_______", 0, linhaAtual++, Grapchics.BRANCO_CLARO);
		Grapchics.desenhaTela("|", 0, linhaAtual, Grapchics.BRANCO_CLARO);
		Grapchics.desenhaTela("|", 6, linhaAtual, Grapchics.BRANCO_CLARO);
		
		Grapchics.desenhaTela((char)179, 10, linhaAtual, corPorta_1);
		Grapchics.desenhaTela((char)179, 10, linhaAtual-1, corPorta_1);
		Grapchics.desenhaTela((char)179, 10, linhaAtual-2, corPorta_1);
		Grapchics.desenhaTela("_", 11, linhaAtual-3, corPorta_1);
		if (Input.getCursorY() == 1){
			Grapchics.desenhaTela((char)3, 11, linhaAtual-4, Grapchics.VERDE_CLARO);
			Grapchics.desenhaTela('@', 11, linhaAtual, Grapchics.BRANCO_CLARO);
		}
		Grapchics.desenhaTela((char)179, 12, linhaAtual, corPorta_1);
		Grapchics.desenhaTela((char)179, 12, linhaAtual-1, corPorta_1);
		Grapchics.desenhaTela((char)179, 12, linhaAtual-2, corPorta_1);
		
		Grapchics.desenhaTela((char)179, 15, linhaAtual, corPorta_2);
		Grapchics.desenhaTela((char)179, 15, linhaAtual-1, corPorta_2);
		Grapchics.desenhaTela((char)179, 15, linhaAtual-2, corPorta_2);
		Grapchics.desenhaTela("_", 16, linhaAtual-3, corPorta_2);
		if (Input.getCursorY() == 2){
			Grapchics.desenhaTela((char)19, 16, linhaAtual-4, Grapchics.VERMELHO_CLARO);
			Grapchics.desenhaTela('@', 16, linhaAtual, Grapchics.BRANCO_CLARO);
		}
		Grapchics.desenhaTela((char)179, 17, linhaAtual, corPorta_2);
		Grapchics.desenhaTela((char)179, 17, linhaAtual-1, corPorta_2);
		Grapchics.desenhaTela((char)179, 17, linhaAtual-2, corPorta_2);
		
		linhaAtual++;
		Grapchics.desenhaTela("____________________", 0, linhaAtual++, Grapchics.PRETO_CLARO);
		if (Input.getCursorY() == 1){
			Grapchics.desenhaTTF("Modo normal", 1, linhaAtual++, Grapchics.AMARELO_CLARO);
		}else Grapchics.desenhaTTF("Modo normal", 0, linhaAtual++, Grapchics.BRANCO_CLARO);
		
		if (Input.getCursorY() == 2){
			Grapchics.desenhaTTF("Modo difícil", 1, linhaAtual++, Grapchics.AMARELO_CLARO);
		}else Grapchics.desenhaTTF("Modo difícil", 0, linhaAtual++, Grapchics.BRANCO_CLARO);
		
		Grapchics.desenhaTela("____________________", 0, linhaAtual++, Grapchics.PRETO_CLARO);
		
		linhaAtual+=10;
		Grapchics.desenhaCentroTTF("Equipe:",linhaAtual++, Grapchics.BRANCO_CLARO);
		Grapchics.desenhaTela("____________________", 0, linhaAtual++, Grapchics.PRETO_CLARO);
			List<Monsters> equipe = Inventory.getEquipeLista();
			for (Monsters monstroEquipe : equipe){
				String nomeMonstroExibido = "";
				
				if (monstroEquipe != null){
					nomeMonstroExibido = monstroEquipe.getNomeMonstro()+" Nv"+monstroEquipe.getNivelAtual();
					Grapchics.desenhaTTF(nomeMonstroExibido, 0, linhaAtual, Grapchics.BRANCO_CLARO);
					TeamDescription.desenhaMonstroElementos(monstroEquipe, linhaAtual, nomeMonstroExibido);
					linhaAtual++;
				}else{
					Grapchics.desenhaTTF("[Vazio]", 0, linhaAtual++, Grapchics.PRETO_CLARO);
				}
			}
		Grapchics.desenhaTela("____________________", 0, linhaAtual++, Grapchics.PRETO_CLARO);
		
		if (Input.getCursorY() <= 0 || Input.getCursorY() > 2){
			Input.setCursorY(1);
		}
	}
	
	private void desenhaRecompensa(){
		int linhaAtual = 0;
		
		Grapchics.desenhaCentroTTF("Assembleia - Resultados", linhaAtual++, Grapchics.BRANCO_CLARO);
		linhaAtual++;
		
		Grapchics.desenhaTTF("Enter: Aceitar recompensa", 0, linhaAtual++, Grapchics.PRETO_CLARO);
		
		Grapchics.desenhaTela("____________________", 0, linhaAtual++, Grapchics.PRETO_CLARO);
		Grapchics.desenhaTTF(">>Reputação final: +"+ganhoReputação+".", 0, linhaAtual++, Grapchics.BRANCO_CLARO);
		if (bonusAliadosVivos) Grapchics.desenhaTTF("Aliados vivos: +"+20+".", 0, linhaAtual++, Grapchics.BRANCO_CLARO);
		Grapchics.desenhaTela("____________________", 0, linhaAtual++, Grapchics.PRETO_CLARO);
	}
	
	// ==================== MÉTODOS AUXILIARES ====================
	
	private void verificarResultadoBatalha(){
		if (this.batalhaAtual != null){
			if (!this.batalhaAtual.foiIniciada()){
				this.batalhaAtual = null;
				return;
			}
			
			if (this.batalhaAtual.verificarVitória()){
				this.vitoria = true;
				this.bonusAliadosVivos = true;
				subEstadoAtual = SubEstadosAssembleia.RECOMPENSA;
			}else{
				this.vitoria = false;
				this.bonusAliadosVivos = false;
				subEstadoAtual = SubEstadosAssembleia.RECOMPENSA;
			}				
			
			this.gerarRecompensa();
			this.batalhaAtual.resetarVitória();
			this.batalhaAtual = null;
			Input.resetarCursor();
		}
	}
	
	private void gerarRecompensa(){
		if (vitoria){
			if (dificuldade){
				ganhoReputação = 30;
			}else ganhoReputação = 20;
			
			if (bonusAliadosVivos) ganhoReputação += 20;
		}else ganhoReputação = 10;
	}
	
	private Troop gerarTropaDesafio(boolean dificuldade){
		List<Monsters> equipeJogador = Inventory.getEquipeLista();
		int somaNiveis = 0;
		int contadorMonstros = 0;
		int quantInimigos = 1;
		int exp = 0;
		int ouro = 0;
		
		for (Monsters m : equipeJogador){
			if (m != null){
				somaNiveis += m.getNivelAtual();
				exp += m.getExpNecessaria();
				contadorMonstros++;
			}
		}
		
		exp = exp/6;
		if (dificuldade) exp *= 1.5;
		
		int nivelAlvo = (contadorMonstros > 0) ? (somaNiveis / contadorMonstros) : 1;
		if (dificuldade) nivelAlvo+=1;
		
		List<Integer> idsValidos = new ArrayList<>();
		int totalMonstros = MonstersManager.getMonstrosExistentesTamanho();
		
		for (int i = 1; i <= totalMonstros; i++){
			Monsters base = MonstersManager.getMonstro(i);
			if (base != null && base.getRaridadeMonstro() != Monsters.Raridades.LENDARIO){
				if (dificuldade){
					if (base.getRaridadeMonstro() != Monsters.Raridades.COMUM && base.getRaridadeMonstro() != Monsters.Raridades.INCOMUM) idsValidos.add(i);
				}else{
					if (base.getRaridadeMonstro() != Monsters.Raridades.RARO && base.getRaridadeMonstro() != Monsters.Raridades.EPICO) idsValidos.add(i);
				}
			}
		}
		
		if (idsValidos.isEmpty()) return TroopManager.getTroop(1); 
		
		List<Troop.Inimigo> inimigos = new ArrayList<>();
		
		if (dificuldade){
			quantInimigos = 3;
		}else quantInimigos = random.nextInt(2)+1;
		
		for (int i = 0; i < quantInimigos; i++){
			int idSorteado = idsValidos.get(random.nextInt(idsValidos.size()));
			Monsters baseMonstro = MonstersManager.getMonstro(idSorteado);
			
			Monsters monstroCopia = new Monsters(baseMonstro);
			
			int nivelFinal = Math.min(Math.max(1, nivelAlvo), monstroCopia.getNivelMaximo());
			
			Troop.Inimigo inimigo = new Troop.Inimigo(monstroCopia, nivelFinal, false, true);
			
			monstroCopia.limparHabilidadesAtivas();
			
			List<Skills> desbloqueadas = new ArrayList<>(monstroCopia.getHabilidadesDesbloqueadas());
			Collections.shuffle(desbloqueadas, random);
			
			int slotsPreenchidos = 0;
			for (Skills skill : desbloqueadas){
				if (slotsPreenchidos >= monstroCopia.getQuantidadeMaxSlotsHabilidade()) break;
				
				if (!skill.isTipoEspecial(skill.getTipoHabilidade())){
					monstroCopia.adicionarHabilidadeAtiva(skill);
					slotsPreenchidos++;
				}
			}
			
			inimigos.add(inimigo);
		}
		
		if (dificuldade){
			ouro = 50;
		}else ouro = 25;
		
		return new Troop(-1, "Mr. CPU", inimigos, exp, ouro);
	}
	
	// ==================== OUTROS ====================
	
   //===
}