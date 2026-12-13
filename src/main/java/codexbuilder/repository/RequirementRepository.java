package codexbuilder.repository;

import java.util.List;

import codexbuilder.model.requirements.AbstractRequirement;

public interface RequirementRepository {
	
	List<AbstractRequirement> findAll();
	
	AbstractRequirement findById(Long id);
	
	AbstractRequirement save(AbstractRequirement req);
	
	void delete(AbstractRequirement req);
	
	void initializeWargear(AbstractRequirement req);
	
	List<String> findUsageDescriptions(Long requirementId);
	
}
