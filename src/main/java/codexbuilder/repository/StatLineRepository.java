package codexbuilder.repository;

import java.util.List;

import codexbuilder.model.AbstractStatLine;

public interface StatLineRepository {

	List<AbstractStatLine> findAll();
	
	AbstractStatLine findById(Long id);
	
	AbstractStatLine save(AbstractStatLine statLine);
	
	void delete(AbstractStatLine statLine);
	
	List<String> findUsageDescriptions(Long statLineId);
	
}
