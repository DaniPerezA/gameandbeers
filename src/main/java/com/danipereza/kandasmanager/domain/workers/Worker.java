package com.danipereza.kandasmanager.domain.workers;

import org.springframework.scheduling.annotation.Async;

public interface Worker {
	
	@Async
	public void work();
}
