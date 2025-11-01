package com.example.conference.service;

import com.example.conference.model.Registration;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class RegistrationService {
    
    private final Map<Long, Registration> registrations = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);
    
    public RegistrationService() {
        Registration sample1 = new Registration(
                idGenerator.getAndIncrement(),
                "John Doe",
                "john.doe@example.com",
                "Tech Corp",
                "+1-555-0100",
                "Interested in AI sessions"
        );
        Registration sample2 = new Registration(
                idGenerator.getAndIncrement(),
                "Jane Smith",
                "jane.smith@example.com",
                "Innovation Labs",
                "+1-555-0200",
                "Looking forward to networking"
        );
        registrations.put(sample1.getId(), sample1);
        registrations.put(sample2.getId(), sample2);
    }
    
    public List<Registration> getAllRegistrations() {
        return new ArrayList<>(registrations.values());
    }
    
    public Optional<Registration> getRegistrationById(Long id) {
        return Optional.ofNullable(registrations.get(id));
    }
    
    public Registration createRegistration(Registration registration) {
        Long id = idGenerator.getAndIncrement();
        registration.setId(id);
        registrations.put(id, registration);
        return registration;
    }
    
    public Optional<Registration> updateRegistration(Long id, Registration updatedRegistration) {
        if (!registrations.containsKey(id)) {
            return Optional.empty();
        }
        updatedRegistration.setId(id);
        registrations.put(id, updatedRegistration);
        return Optional.of(updatedRegistration);
    }
    
    public boolean deleteRegistration(Long id) {
        return registrations.remove(id) != null;
    }
    
    public boolean existsById(Long id) {
        return registrations.containsKey(id);
    }
}
