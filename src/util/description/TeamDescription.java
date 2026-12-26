package util.description;

import bestiary.Monsters;

import util.Grapchics;

import java.awt.Color;
import java.util.List;

public class TeamDescription {
	
    private TeamDescription(){
    }
    
	public static void desenhaMonstroElementos(Monsters monstro, int linhaAtual, String nomeMonstro){
		int tamanhoTexto = nomeMonstro.length();
		
		Monsters.Elementos[] elementos = monstro.getElementosAtuaisValores();
		if (elementos == null || elementos.length == 0) return;
		
		Grapchics.desenhaTTF("(", tamanhoTexto+1, linhaAtual, Grapchics.BRANCO_CLARO);
		
		int colunaX = tamanhoTexto+2;
		int tamanhoElementos = 0;
		
		for (int i = 0; i < elementos.length; i++){
			Monsters.Elementos elemento = elementos[i];
			if (elemento == null) continue;

			String nomeElemento = elemento.getElementoNome();
			tamanhoElementos += nomeElemento.length();
			
			Color corElemento = monstro.getCorDoElemento(elemento.name());
			
			Grapchics.desenhaTTF(nomeElemento, colunaX, linhaAtual, corElemento);
			colunaX += nomeElemento.length();
			
			if (i < elementos.length - 1){
				Grapchics.desenhaTela((char)47, colunaX, linhaAtual, Grapchics.BRANCO_CLARO);
				colunaX += 1;
				tamanhoElementos += 1;
			}
		}
		Grapchics.desenhaTTF(")",tamanhoTexto+tamanhoElementos+2,linhaAtual,Grapchics.BRANCO_CLARO);
	}
	
    //===
}