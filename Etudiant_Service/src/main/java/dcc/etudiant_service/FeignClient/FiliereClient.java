package dcc.etudiant_service.FeignClient;


import dcc.etudiant_service.DTO.Filiere;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.ArrayList;
import java.util.List;

@FeignClient(
        name = "Filiere-Service",
        url = "http://localhost:8081/v1/filieres" // URL de  microservice filiere
)
public interface FiliereClient {

    @CircuitBreaker(name = "getFiliereService", fallbackMethod = "getFiliere_Fallback")
    @TimeLimiter(name = "getFiliereService", fallbackMethod = "getFiliere_Fallback")
    //used the 3 annotations below for initial testing only to see if they work
    //@Retry(name = "getFiliereService",fallbackMethod = "getFiliere_Fallback")
    //@RateLimiter(name = "getFiliereService",fallbackMethod = "getFiliere_Fallback")
    //@Bulkhead(name = "getFiliereService",fallbackMethod = "getFiliere_Fallback")
    @Cacheable(value = "filiere-cache", key = "#id")
    @GetMapping("/{id}")
    public Filiere getFiliereById(@PathVariable("id") Integer id);


    @Retry(name = "getFiliereService",fallbackMethod = "getAllFiliere_Fallback")
    @RateLimiter(name = "getFiliereService",fallbackMethod = "getAllFiliere_Fallback")
    @Bulkhead(name = "getFiliereService",fallbackMethod = "getAllFiliere_Fallback")
    @GetMapping()
    public List<Filiere> getFiliere();

    
    default Filiere getFiliere_Fallback(Integer id, Exception e) {
        return new Filiere(id,"not existe","not existe");
    }

    default List<Filiere> getAllFiliere_Fallback(Exception e) {
        return new ArrayList<>();
    }
}