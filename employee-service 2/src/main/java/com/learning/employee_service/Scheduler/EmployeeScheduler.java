package com.learning.employee_service.Scheduler;


import com.learning.employee_service.Repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class EmployeeScheduler
{

    private final EmployeeRepository employeeRepository;

    // fixedRate — runs every X milliseconds
    // measured from START of last execution
    // 60000ms = every 1 minute
    @Scheduled(fixedRate = 60000)   // Execute this method automatically at specified interval.Execute this method every 60 seconds.
    public void logEmployeeCount() {
        long count = employeeRepository.count();
        log.info("[SCHEDULER - fixedRate] Total employees in system: {}", count);
    }

    // -----------------------------------------------
    // fixedDelay — runs every X milliseconds
    // measured from END of last execution
    // difference: if task takes 30s and fixedDelay=60s,
    // next run is 90s after start (60s after it finishes)
    // -----------------------------------------------
    @Scheduled(fixedDelay = 120000) // Run this method automatically in background
    // fixedDelay - After current execution finishes, wait for specified time, then execute method again.
    public void cleanupLog() {
        log.info("[SCHEDULER - fixedDelay] Running cleanup check at: {}",
                java.time.LocalDateTime.now());
    }

    // -----------------------------------------------
    // cron — runs on a specific schedule like Unix cron
    // "0 0 * * * *" = top of every hour
    // "0 0 9 * * MON-FRI" = 9AM every weekday
    // "0 */5 * * * *" = every 5 minutes
    // -----------------------------------------------
    @Scheduled(cron = "0 0 9 * * MON-FRI")  // Runs at specific dates and times based on schedule.
    public void morningEmployeeReport() {
        log.info("[SCHEDULER - cron] Good morning! Generating employee report...");
        long count = employeeRepository.count();
        log.info("[SCHEDULER - cron] Active employees: {}", count);
    }

}
