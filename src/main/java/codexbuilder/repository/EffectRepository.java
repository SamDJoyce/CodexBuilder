package codexbuilder.repository;

import java.util.List;

import codexbuilder.model.effects.AbstractEffect;

public interface EffectRepository {

	
	List<AbstractEffect> findAll();
	
	AbstractEffect findById(Long id);
	
	AbstractEffect save(AbstractEffect effect);
	
	void delete(AbstractEffect effect);
	
	void initializeWargear(AbstractEffect effect);
	
	List<String> findUsageDescriptions(Long effectId);
	
}
