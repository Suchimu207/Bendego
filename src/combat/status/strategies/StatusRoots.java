package combat.status.strategies;

import bestiary.Monsters;
import bestiary.Skills;

import combat.status.StatusBase;
import combat.status.StatusData;

public class StatusRoots extends StatusBase {
	private int duraçãoBase, duraçãoAtual;
	private boolean isAtivo;
	
	private int speedRemovida;
	
    public StatusRoots(StatusData dados){
        super(dados);
		this.duraçãoBase = 0;
		this.duraçãoAtual = 0;
		this.isAtivo = false;
    }
	
    @Override
    public void aplicar(Monsters alvo, int duraçãoBase){
		if (duraçãoBase <= 0) return;
		
		this.duraçãoBase = duraçãoBase;
		this.duraçãoAtual = this.duraçãoBase;
		this.isAtivo = true;
		
		int speedAtualCombate = alvo.getSpeedAtualCombate();
        int valorRemovido = (int) Math.ceil(speedAtualCombate * 0.25);
        this.speedRemovida = valorRemovido;
        
        alvo.setSpeedAtualCombate(speedAtualCombate - valorRemovido);
		
		alvo.receberStatus(this);
    }
	
    @Override
    public void checar(Monsters alvo){
		if (duraçãoAtual <= 0) return;
		
		int dano = (int) Math.ceil(alvo.getVidaAtualCombateMaxima() * (2 / 100.0));
		alvo.perderVidaSemEscudo(dano);	
    }
	
	@Override
	public void reduzirDuração(Monsters alvo){
		duraçãoAtual -= 1;
		if (duraçãoAtual <= 0){
			isAtivo = false;
			int speedAtual = alvo.getSpeedAtualCombate();
            alvo.setSpeedAtualCombate(speedAtual+this.speedRemovida);
		}			
	}
	
	@Override
	public void renovarDuração(){
		if (duraçãoBase <= 0) return;
		
		duraçãoAtual = duraçãoBase;
	}
	
	@Override
	public int getId(){
		return this.dados.getId();
	}
	
    @Override
    public boolean isAtivo(){
        return isAtivo;
    }

    @Override
    public boolean isPositivo(){
        return false; 
    }

    @Override
    public String getNome(){
        return this.dados.getNome();
    }

    @Override
    public String getSubtipo(){
        return this.dados.getSubtipo(); 
    }
	
	@Override
	public int getDuraçãoBase(){
		return this.duraçãoBase;
	}
	
	@Override
	public int getDuraçãoAtual(){
		return this.duraçãoAtual;
	}
	
	//===
}