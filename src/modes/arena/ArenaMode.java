package modes.arena;

import main.Terminal;

import bestiary.*;
import combat.Battle;
import combat.effects.Effects;
import combat.status.StatusBase;

import main.inventory.Inventory;
import main.Terminal;
import main.Player;
import main.Shop;

import manager.ArenaModeManager;
import manager.MonstersManager;
import manager.StatusManager;

import util.Audio;
import util.GameState;
import util.Grapchics;
import util.Input;
import util.description.TeamDescription;

import world.Maps;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import java.util.LinkedHashMap;
import java.util.Map;

import java.util.Random;

import java.awt.event.KeyEvent;

import java.awt.Color;

public class ArenaMode implements GameState{
	private enum SubEstadosArena{
		TORNEIO("Torneio"),
		RECOMPENSA("Recompensa"),
		BONUS("Bônus");
		
		private final String nome;
		
		SubEstadosArena(String nome){
			this.nome = nome;
		}
		
		public String getSubEstadoNome(){
			return nome;
		}
	}
	
	private final Random random = new Random();
	
	private SubEstadosArena subEstadoAtual = null;
	private Map<Integer, Tournament> torneios;
	private List<Effects> buffs;
	private List<Effects> buffsAtuais;
	private Effects buffGanho;
	private Tournament torneioAtual;
	
	private int torneioSelecionado = 0;
	private int rodadaAtual = -1;
	private int rodadaBuff = 0;
	
	private Monsters monstroDesbloqueado = null;
	
	private Battle batalhaAtual;
	
    public ArenaMode(){
		this.monstroDesbloqueado = null;
		this.buffsAtuais = new ArrayList<Effects>();
		this.rodadaBuff = 0;
		this.torneioSelecionado = -1;
		this.batalhaAtual = null;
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
			desenhaTorneios();
		}else if (subEstadoAtual == SubEstadosArena.TORNEIO){
			desenhaTorneioAtual();
		}else if (subEstadoAtual == SubEstadosArena.RECOMPENSA){
			desenhaRecompensa();
		}else if (subEstadoAtual == SubEstadosArena.BONUS){
			desenhaBônus();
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
			torneioSelecionado = -1;
		}
	}
	
	private void teclaBaixo(){
		if (subEstadoAtual == null){
			Input.incrementarCursorY();
			torneioSelecionado = -1;
		}
	}
	
	private void teclaEnter(){
		if (this.batalhaAtual != null) return;
		
		if (subEstadoAtual == null){
            if (torneioSelecionado > 0 && ArenaModeManager.getTorneios().containsKey(torneioSelecionado)){
				Tournament torneio = ArenaModeManager.getTorneio(torneioSelecionado);
				if (Player.getTorneiosVencidos() >= torneio.getTorneiosRequeridos()){
					this.torneioAtual = ArenaModeManager.getTorneio(torneioSelecionado);
					subEstadoAtual = SubEstadosArena.TORNEIO;
					Input.resetarCursor();
					this.rodadaAtual = 1;
					Input.setCursorY(rodadaAtual);
				}
            }
        }else{
			switch (subEstadoAtual){
				case TORNEIO:
					if (this.rodadaBuff == 3){
						buffGanho = adicionarBuff();
						subEstadoAtual = SubEstadosArena.BONUS;
						break;
					}
					this.batalhaAtual = new Battle(torneioAtual.getBatalha(rodadaAtual), buffsAtuais);
					
					Terminal.setEstadoAnterior(this);
					Terminal.mudarEstado(this.batalhaAtual);
				break;
				case RECOMPENSA:
					subEstadoAtual = null;
					torneioAtual = null;
					Input.resetarCursor();
				break;
				case BONUS:
					this.rodadaBuff = 0;
					subEstadoAtual = SubEstadosArena.TORNEIO;
				break;
			}
		}
	}
	
	private void teclaShift(){
	}
	
	private void teclaInventário(){
		if (this.subEstadoAtual == SubEstadosArena.TORNEIO && this.rodadaBuff != 3){
            this.subEstadoAtual = null;
			buffsAtuais.clear();
            Input.resetarCursor();
            Input.setCursorY(4);
        }else{
			if (this.rodadaBuff == 3) return;
			Terminal.setEstadoAnterior(this);
			Terminal.mudarEstado(new Inventory());
        }
	}
	
	private void teclaEsc(){
		if (subEstadoAtual == null){
			this.torneioSelecionado = -1;
			Terminal.mudarEstado(new Maps());
		}
	}
	
	// ==================== DESENHO ====================
	
	private void desenhaTorneios(){
		torneios = ArenaModeManager.getTorneios();
		if (torneios == null || torneios.size() <= 0) return;
		
		int linhaAtual = 0;
		int linhaInicio = 0;
		int linhaFim = 0;
		
		Grapchics.desenhaCentroTTF("Arena - Torneios", linhaAtual++, Grapchics.BRANCO_CLARO);
		Grapchics.desenhaTTF("ESC: Sair", 0, linhaAtual++, Grapchics.PRETO_CLARO);
		Grapchics.desenhaTTF("E: Abrir inventário", 0, linhaAtual++, Grapchics.PRETO_CLARO);
		Grapchics.desenhaTTF("Enter: Selecionar torneio", 0, linhaAtual++, Grapchics.PRETO_CLARO);
		
		Grapchics.desenhaTela("____________________",0,linhaAtual++, Grapchics.PRETO_CLARO);
		
		linhaInicio = linhaAtual;
		
		for (Map.Entry<Integer, Tournament> entry : torneios.entrySet()){
            int indice = entry.getKey();
            Tournament torneio = entry.getValue();
			
			int torneioFinalizado = torneio.isConcluido() ? 15 : 0;
			boolean desbloqueado = Player.getTorneiosVencidos() >= torneio.getTorneiosRequeridos();
			
            if (Input.getCursorY() == linhaAtual){
				if (desbloqueado){
					Grapchics.desenhaHibrido(torneio.getNomeTorneio(), torneioFinalizado, 1, linhaAtual++, Grapchics.AMARELO_CLARO);
					torneioSelecionado = indice;
				}else{
					Grapchics.desenhaHibrido(torneio.getNomeTorneio(), torneioFinalizado, 1, linhaAtual++, Grapchics.AMARELO_CLARO);
				}
            }else{
				Color cor = desbloqueado ? Grapchics.BRANCO_CLARO : Grapchics.PRETO_CLARO;
				Grapchics.desenhaHibrido(torneio.getNomeTorneio(), torneioFinalizado, 0, linhaAtual++, cor);
            }
        }
		
		linhaFim = linhaAtual;
		
		Grapchics.desenhaTela("____________________",0,linhaAtual++, Grapchics.PRETO_CLARO);
		linhaAtual += 10;
		
		Grapchics.desenhaCentroTTF("Equipe:",linhaAtual++, Grapchics.BRANCO_CLARO);
		Grapchics.desenhaTela("____________________",0,linhaAtual++, Grapchics.PRETO_CLARO);
		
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
		
		Grapchics.desenhaTela("____________________",0,linhaAtual++, Grapchics.PRETO_CLARO);
		
		if (Input.getCursorY() == 0) Input.setCursorY(linhaInicio);
		if (Input.getCursorY() < linhaInicio){
			Input.setCursorY(linhaFim-1);
		}else if (Input.getCursorY() > linhaFim-1){
			Input.setCursorY(linhaInicio);
		}
	}
	
	private void desenhaTorneioAtual(){
		if (torneioAtual == null) return;
		
        int linhaAtual = 0;
		int tamanhoNomeTorneio = torneioAtual.getNomeTorneio().length();
		String linhaDinâmica = "_".repeat(tamanhoNomeTorneio);
		
		Grapchics.desenhaCentro(linhaDinâmica, linhaAtual++, Grapchics.PRETO_CLARO);
        Grapchics.desenhaCentroTTF(torneioAtual.getNomeTorneio(), linhaAtual++, Grapchics.BRANCO_CLARO);
		Grapchics.desenhaCentro(linhaDinâmica, linhaAtual++, Grapchics.PRETO_CLARO);
		
		linhaAtual++;
		
        if (this.rodadaBuff != 3) Grapchics.desenhaTTF("E: Voltar", 0, linhaAtual++, Grapchics.PRETO_CLARO);
        if (this.rodadaBuff == 3){
			Grapchics.desenhaTTF("Enter: Pegar bônus", 0, linhaAtual++, Grapchics.PRETO_CLARO);
		}else Grapchics.desenhaTTF("Enter: Iniciar Rodada", 0, linhaAtual++, Grapchics.PRETO_CLARO);			
		
        Grapchics.desenhaTela("____________________", 0, linhaAtual++, Grapchics.PRETO_CLARO);
		
		int totalBatalhas = torneioAtual.getTotalBatalhas();
		int rodadaBônus = 1;
		
        for (int i = totalBatalhas; i >= 1; i--){
			rodadaBônus++;
			
            Troop tropaInimiga = torneioAtual.getBatalha(i);
            String infoTropa = "Rodada "+i+":"+tropaInimiga.getNomeTropa();
			int tamanhoTexto = infoTropa.length();
			
			if (Input.getCursorY() == i){
				if (this.rodadaBuff == 3){
					String infoRodadaBônus = "Rodada "+i+":"+"[???]";
					int tamanhoTextoBônus = infoRodadaBônus.length();
					Grapchics.desenhaTTF(infoRodadaBônus, 0, linhaAtual, Grapchics.BRANCO_CLARO);
					Grapchics.desenhaTela((char)17, tamanhoTextoBônus+1, linhaAtual++, Grapchics.AMARELO_CLARO);
					continue;
				}
				Grapchics.desenhaTTF(infoTropa, 0, linhaAtual, Grapchics.AMARELO_CLARO);
				Grapchics.desenhaTela((char)17, tamanhoTexto+1, linhaAtual++, Grapchics.AMARELO_CLARO);
			}else{
				Grapchics.desenhaTTF(infoTropa, 0, linhaAtual++, Grapchics.BRANCO_CLARO);
			}
        }
		
        Grapchics.desenhaTela("____________________", 0, linhaAtual++, Grapchics.PRETO_CLARO);
	}
	
	private void desenhaRecompensa(){
		if (monstroDesbloqueado == null) return;
		Grapchics.desenhaCentroTTF("Monstro desbloqueado: ", 10, Grapchics.BRANCO_CLARO);
		Grapchics.desenhaCentroTTF(monstroDesbloqueado.getNomeMonstro(), 11, Grapchics.BRANCO_CLARO);
	}
	
	private void desenhaBônus(){
		if (buffGanho == null) return;
		
		StatusBase status = StatusManager.getStatusPorId(buffGanho.getValor());
		String nomeBuff = (status != null) ? status.getNome() : "Bônus #" + buffGanho.getValor();
		int turnos = buffGanho.getTurnos();
		
		Grapchics.desenhaCentroTTF("Bônus obtido!!", 6, Grapchics.AMARELO_CLARO);
		Grapchics.desenhaCentroTTF(nomeBuff, 11, Grapchics.VERDE_CLARO);
		
		String duraçãoTexto = "Duração: "+turnos;
		String turnosTexto = turnos >= 2 ? " turnos" : " turno";
		duraçãoTexto += turnosTexto;
		
		Grapchics.desenhaCentroTTF(duraçãoTexto, 13, Grapchics.BRANCO_CLARO);
		
		Grapchics.desenhaCentroTTF("[ENTER]: Continuar.", 16, Grapchics.AMARELO_CLARO);
	}
	
	// ==================== MÉTODOS AUXILIARES ====================
	
	private Effects adicionarBuff(){
		List<Effects> buffsGlobais = ArenaModeManager.getBuffs();
		if (buffsGlobais == null || buffsGlobais.size() <= 0) return null;
		
		Effects efeito = null;
		for (int i = 0; i <= buffsGlobais.size(); i++){
			int id = random.nextInt(buffsGlobais.size());
			efeito = buffsGlobais.get(id);
			if (!buffsAtuais.contains(efeito)){
				buffsAtuais.add(efeito);
				break;
			}
		}
		return efeito;
	}
	
	private void torneioVencido(){
		if (torneioAtual != null && rodadaAtual > torneioAtual.getTotalBatalhas()){
			if (!torneioAtual.isConcluido()){
				subEstadoAtual = SubEstadosArena.RECOMPENSA;
				
				int idRecompensa = torneioAtual.getRecompensaMonstro();
				
				Inventory.adicionarMonstroInventário(idRecompensa);
				Shop.adicionarItemEstoque(idRecompensa, 500);
				
				Audio.tocarSom("Item", 0.2f);
				
				monstroDesbloqueado = MonstersManager.getMonstro(idRecompensa);
				
				Player.registrarTorneioVencido();
				torneioAtual.setConcluido(true);
			}
			if (buffsAtuais != null) buffsAtuais.clear();
		}
	}
	
	private void verificarResultadoBatalha(){
		if (this.batalhaAtual != null){
			if (!this.batalhaAtual.foiIniciada()){
				this.batalhaAtual = null;
				Input.setCursorY(rodadaAtual);
				return;
			}
			
			if (this.batalhaAtual.verificarVitória()){
				
				this.rodadaAtual++;
				this.rodadaBuff++;
				
				Input.setCursorY(this.rodadaAtual);
				
				if (subEstadoAtual == SubEstadosArena.TORNEIO){
					torneioVencido();
				}
            
				this.batalhaAtual.resetarVitória();
			}else{
				this.rodadaAtual = 1;
				this.rodadaBuff = 0;
				subEstadoAtual = null;
				if (buffsAtuais != null) buffsAtuais.clear();
				Input.resetarCursor();
				this.batalhaAtual.resetarVitória();
			}
			
			this.batalhaAtual = null; 
		}
	}
	
	// ==================== OUTROS ====================
	
   //===
}