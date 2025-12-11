package com.danipereza.kandasmanager.services;

import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;

import com.danipereza.kandasmanager.domain.workers.Worker;

public class SchedulerService {
	
	protected static Logger logger = Logger.getLogger(SchedulerService.class);
	 
	@Autowired
	private Worker worker;
	 
	/**
	 * This method is scheduled through <task:scheduled-tasks>
	 * element in webmvc-config.xml 
	 */
	//@Scheduled(fixedDelay=5000)
	//@Scheduled(fixedRate=5000)
	//@Scheduled(cron="*/5 * * * * ?")
	public void doSchedule() {
		if (logger.isDebugEnabled())	{
			logger.debug("***** Start schedule *****");
		}
	   
		worker.work();
	    
		if (logger.isDebugEnabled())	{
			logger.debug("***** End schedule *****");
		}
	}
	
}
