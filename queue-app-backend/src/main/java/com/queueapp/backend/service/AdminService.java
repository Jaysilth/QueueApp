package com.queueapp.backend.service;

import com.queueapp.backend.dto.OperatingHoursDto;
import com.queueapp.backend.dto.ServiceDto;
import com.queueapp.backend.dto.UserDto;
import com.queueapp.backend.entity.OperatingHours;
import com.queueapp.backend.entity.ServiceEntity;
import com.queueapp.backend.entity.User;
import com.queueapp.backend.errorhandling.BadRequestException;
import com.queueapp.backend.errorhandling.ConflictException;
import com.queueapp.backend.errorhandling.ResourceNotFoundException;
import com.queueapp.backend.repository.OperatingHoursRepository;
import com.queueapp.backend.repository.ServiceRepository;
import com.queueapp.backend.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class AdminService {

    private static final Logger log = LoggerFactory.getLogger(AdminService.class);

    private final UserRepository userRepository;
    private final ServiceRepository serviceRepository;
    private final OperatingHoursRepository operatingHoursRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(UserRepository userRepository,
                        ServiceRepository serviceRepository,
                        OperatingHoursRepository operatingHoursRepository,
                        PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.serviceRepository = serviceRepository;
        this.operatingHoursRepository = operatingHoursRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserDto createUser(UserDto userDto) {
        if (userRepository.existsByUsername(userDto.getUsername())) {
            throw new ConflictException("Username already exists");
        }
        if (userRepository.existsByEmail(userDto.getEmail())) {
            throw new ConflictException("Email already exists");
        }

        User user = new User();
        user.setUsername(userDto.getUsername());
        user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        user.setEmail(userDto.getEmail());
        user.setFullName(userDto.getFullName());
        user.setPhoneNumber(userDto.getPhoneNumber());
        user.setRole(userDto.getRole());
        user.setActive(true);

        User saved = userRepository.save(user);
        log.info("Created user: {} with role: {}", saved.getUsername(), saved.getRole());

        return toUserDto(saved);
    }

    @Transactional(readOnly = true)
    public List<UserDto> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toUserDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UserDto> getUsersByRole(String role) {
        return userRepository.findAll().stream()
                .filter(u -> u.getRole().equals(role))
                .map(this::toUserDto)
                .collect(Collectors.toList());
    }

    public UserDto updateUser(Long id, UserDto userDto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));

        user.setFullName(userDto.getFullName());
        user.setEmail(userDto.getEmail());
        user.setPhoneNumber(userDto.getPhoneNumber());
        if (userDto.getPassword() != null && !userDto.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        }

        User saved = userRepository.save(user);
        return toUserDto(saved);
    }

    public UserDto toggleUserActive(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        user.setActive(!user.isActive());
        User saved = userRepository.save(user);
        log.info("Toggled user active status: {} -> {}", saved.getUsername(), saved.isActive());
        return toUserDto(saved);
    }

    public ServiceDto createService(ServiceDto serviceDto) {
        if (serviceRepository.findByName(serviceDto.getName()).isPresent()) {
            throw new ConflictException("Service name already exists");
        }

        ServiceEntity service = new ServiceEntity();
        service.setName(serviceDto.getName());
        service.setDescription(serviceDto.getDescription());
        service.setDurationMinutes(serviceDto.getDurationMinutes());
        service.setMaxCapacity(serviceDto.getMaxCapacity());
        service.setIsActive(true);

        ServiceEntity saved = serviceRepository.save(service);
        log.info("Created service: {}", saved.getName());

        return toServiceDto(saved);
    }

    @Transactional(readOnly = true)
    public List<ServiceDto> getAllServices() {
        return serviceRepository.findAll().stream()
                .map(this::toServiceDto)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ServiceDto> getActiveServices() {
        return serviceRepository.findByIsActiveTrue().stream()
                .map(this::toServiceDto)
                .collect(Collectors.toList());
    }

    public ServiceDto updateService(Long id, ServiceDto serviceDto) {
        ServiceEntity service = serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service", id));

        service.setName(serviceDto.getName());
        service.setDescription(serviceDto.getDescription());
        service.setDurationMinutes(serviceDto.getDurationMinutes());
        service.setMaxCapacity(serviceDto.getMaxCapacity());

        ServiceEntity saved = serviceRepository.save(service);
        return toServiceDto(saved);
    }

    public ServiceDto toggleServiceActive(Long id) {
        ServiceEntity service = serviceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service", id));
        service.setIsActive(!service.getIsActive());
        ServiceEntity saved = serviceRepository.save(service);
        return toServiceDto(saved);
    }

    public OperatingHoursDto setOperatingHours(OperatingHoursDto dto) {
        OperatingHours hours = operatingHoursRepository.findByDayOfWeek(dto.getDayOfWeek())
                .orElse(new OperatingHours());

        hours.setDayOfWeek(dto.getDayOfWeek());
        hours.setOpen(dto.isOpen());
        hours.setOpeningTime(dto.getOpeningTime());
        hours.setClosingTime(dto.getClosingTime());
        hours.setSlotDurationMinutes(dto.getSlotDurationMinutes());

        OperatingHours saved = operatingHoursRepository.save(hours);
        log.info("Set operating hours for day: {}", saved.getDayOfWeek());

        return toOperatingHoursDto(saved);
    }

    @Transactional(readOnly = true)
    public List<OperatingHoursDto> getAllOperatingHours() {
        return operatingHoursRepository.findAll().stream()
                .map(this::toOperatingHoursDto)
                .collect(Collectors.toList());
    }

    private UserDto toUserDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setFullName(user.getFullName());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setRole(user.getRole());
        dto.setActive(user.isActive());
        dto.setCreatedAt(user.getCreatedAt());
        return dto;
    }

    private ServiceDto toServiceDto(ServiceEntity service) {
        ServiceDto dto = new ServiceDto();
        dto.setId(service.getId());
        dto.setName(service.getName());
        dto.setDescription(service.getDescription());
        dto.setDurationMinutes(service.getDurationMinutes());
        dto.setMaxCapacity(service.getMaxCapacity());
        dto.setIsActive(service.getIsActive());
        return dto;
    }

    private OperatingHoursDto toOperatingHoursDto(OperatingHours hours) {
        OperatingHoursDto dto = new OperatingHoursDto();
        dto.setId(hours.getId());
        dto.setDayOfWeek(hours.getDayOfWeek());
        dto.setOpen(hours.isOpen());
        dto.setOpeningTime(hours.getOpeningTime());
        dto.setClosingTime(hours.getClosingTime());
        dto.setSlotDurationMinutes(hours.getSlotDurationMinutes());
        return dto;
    }
}
