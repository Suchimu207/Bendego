package manager;

import bestiary.Monsters;
import bestiary.Skills;

import combat.effects.Effects;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import java.io.FileReader;
import java.io.IOException;

import java.nio.file.*;   

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;

public final class SkillsManager {
	private static String conteudoJson;
	private static Path caminho;
	
	private static Map<Integer, Skills> skillsExistentes; 
	private static Skills skillCarregada;
	private static JSONObject skills;
	private static JSONArray skillsArray;
	private static JSONArray elementosArray;
	private static JSONArray efeitosArray;
	
	private SkillsManager(){
	}
	
	protected final static void carregarHabilidades(){
		try{
			caminho = Paths.get("data", "system", "skills.json");
			conteudoJson = Files.readString(caminho);
			
			skillsExistentes = new HashMap<Integer, Skills>();
			skillsArray = new JSONArray(conteudoJson);
			
			for (int i = 0; i < skillsArray.length(); i++){
				skills = skillsArray.getJSONObject(i);
				
				Monsters.Elementos elementoConvertido = Monsters.Elementos.valueOf(skills.getString("elemento"));
				Skills.TipoHabilidade tipoConvertido = Skills.TipoHabilidade.valueOf(skills.getString("tipo"));
				Skills.TipoAlvo alvoConvertido = Skills.TipoAlvo.valueOf(skills.getString("alvo"));
				
				skillCarregada = new Skills(
					skills.getInt("id"),
					skills.getString("nome"),
					elementoConvertido,
					tipoConvertido,
					alvoConvertido,
					skills.optInt("poder", 0),
					skills.optInt("precisaoBase", 0),
					skills.optInt("estamina", 0),
					skills.optInt("recarga", 0),
					skills.optDouble("lifeSteal", 0.0)
				);
				
				efeitosArray = skills.optJSONArray("efeitos");
				if (efeitosArray != null){
					for (int e = 0; e < efeitosArray.length(); e++){
						JSONObject efeitoObj = efeitosArray.getJSONObject(e);
						
						String tipo = efeitoObj.getString("efeito");
						int alvo = efeitoObj.optInt("alvo", -1);
						int valor = efeitoObj.optInt("valor", 0);
						int chance = efeitoObj.optInt("chance", 0);
						int turnos = efeitoObj.optInt("turnos", 0);
						
						Effects efeito = new Effects(tipo, alvo, valor, chance, turnos);
						skillCarregada.adicionarEfeito(efeito);
					}
				}
				
				skillsExistentes.put(skillCarregada.getIdHabilidade(), skillCarregada);
			}
        
        System.out.println(">>Habilidades carregadas: " +skillsExistentes.size());
		}catch (IOException | IllegalArgumentException | JSONException e){ 
			System.out.println("Erro ao carregar habilidades: "+e.getMessage());
		}
	}
	
	public static Map<Integer, Skills> getSkillsExistentes(){
		return skillsExistentes;
	}
	
	//===
}