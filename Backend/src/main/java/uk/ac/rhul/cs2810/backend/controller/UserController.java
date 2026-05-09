package uk.ac.rhul.cs2810.backend.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.rhul.cs2810.backend.model.PendingStaff;
import uk.ac.rhul.cs2810.backend.model.Table;
import uk.ac.rhul.cs2810.backend.model.User;
import uk.ac.rhul.cs2810.backend.model.Waiter;
import uk.ac.rhul.cs2810.backend.repository.PendingStaffRepository;
import uk.ac.rhul.cs2810.backend.repository.TableRepository;
import uk.ac.rhul.cs2810.backend.repository.UserRepository;
import uk.ac.rhul.cs2810.backend.repository.WaiterRepository;

/**
 * REST controller for user registration and login.
 */
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

  private static final int STAFF_CODE = 111;

  private final UserRepository userRepository;
  private final BCryptPasswordEncoder passwordEncoder;
  private final WaiterRepository waiterRepository;
  private final TableRepository tableRepository;
  private final PendingStaffRepository pendingStaffRepository;

  /**
   * Constructs a UserController with the given repositories and password encoder.
   *
   * @param userRepository        the user repository
   * @param passwordEncoder       the BCrypt password encoder
   * @param waiterRepository      the waiter repository
   * @param tableRepository       the table repository
   * @param pendingStaffRepository the pending staff repository
   */
  public UserController(UserRepository userRepository, BCryptPasswordEncoder passwordEncoder,
      WaiterRepository waiterRepository, TableRepository tableRepository,
      PendingStaffRepository pendingStaffRepository) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.waiterRepository = waiterRepository;
    this.tableRepository = tableRepository;
    this.pendingStaffRepository = pendingStaffRepository;
  }

  /**
   * Submits a new staff registration request for manager approval.
   * If staff code is a manager code (333), registers immediately.
   *
   * @param body map containing email, firstName, lastName, password, staffCode
   * @return a response indicating success or the specific validation failure
   */
  @PostMapping("/register")
  public ResponseEntity<String> register(@RequestBody Map<String, Object> body) {
    String email = (String) body.get("email");
    String firstName = (String) body.get("firstName");
    String lastName = (String) body.get("lastName");
    String password = (String) body.get("password");
    final int staffCode = body.get("staffCode") instanceof Integer
        ? (Integer) body.get("staffCode")
        : Integer.parseInt(String.valueOf(body.get("staffCode")));

    if (email == null || !email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
      return ResponseEntity.status(400).body("Please enter a valid email address.");
    }
    if (firstName == null || firstName.trim().isEmpty()) {
      return ResponseEntity.status(400).body("Please enter your first name.");
    }
    if (lastName == null || lastName.trim().isEmpty()) {
      return ResponseEntity.status(400).body("Please enter your last name.");
    }

    // Manager code — register immediately
    if (staffCode == 333) {
      if (userRepository.findByEmail(email) != null) {
        return ResponseEntity.status(409)
            .body("An account with this email address already exists.");
      }
      User user = new User();
      user.setEmail(email);
      user.setFirstName(firstName);
      user.setLastName(lastName);
      user.setUsername(email);
      user.setRole("MANAGER");
      user.setPassword(passwordEncoder.encode(password));
      user.setOnline(false);
      user.setStaffCode(staffCode);
      userRepository.save(user);
      return ResponseEntity.ok("Registered successfully");
    }

    // Staff code validation — must be 111 to submit for approval
    if (staffCode != STAFF_CODE) {
      return ResponseEntity.status(400)
          .body("The staff code you entered is invalid. Please check and try again.");
    }

    // Check not already registered
    if (userRepository.findByEmail(email) != null) {
      return ResponseEntity.status(409)
          .body("An account with this email address already exists."
              + " Please use a different email or log in.");
    }

    // Check not already pending
    if (pendingStaffRepository.findByEmail(email).isPresent()) {
      return ResponseEntity.status(409)
          .body("A registration request for this email is already pending approval.");
    }

    PendingStaff pending = new PendingStaff();
    pending.setEmail(email);
    pending.setFirstName(firstName);
    pending.setLastName(lastName);
    pending.setPassword(passwordEncoder.encode(password));
    pendingStaffRepository.save(pending);

    return ResponseEntity.ok("PENDING");
  }

  /**
   * Returns the approval status of a pending registration by email.
   *
   * @param email the email to check
   * @return PENDING if still waiting, APPROVED if approved, NOT_FOUND if unknown
   */
  @GetMapping("/status/{email}")
  public ResponseEntity<Map<String, String>> getStatus(@PathVariable String email) {
    Map<String, String> result = new HashMap<>();

    // If they're in users table, they've been approved
    User user = userRepository.findByEmail(email);
    if (user != null) {
      result.put("status", "APPROVED");
      return ResponseEntity.ok(result);
    }

    // If still pending
    if (pendingStaffRepository.findByEmail(email).isPresent()) {
      result.put("status", "PENDING");
      return ResponseEntity.ok(result);
    }

    result.put("status", "NOT_FOUND");
    return ResponseEntity.ok(result);
  }

  /**
   * Returns all pending staff registrations.
   *
   * @return list of pending staff
   */
  @GetMapping("/pending")
  public ResponseEntity<List<PendingStaff>> getPendingStaff() {
    return ResponseEntity.ok(pendingStaffRepository.findAll());
  }

  /**
   * Approves a pending staff registration and assigns a role.
   *
   * @param id   the pending staff id
   * @param body map containing the role to assign (WAITER or KITCHEN)
   * @return 200 on success, 404 if not found, 400 if invalid role
   */
  @PostMapping("/pending/{id}/approve")
  public ResponseEntity<String> approvePending(@PathVariable Long id,
      @RequestBody Map<String, String> body) {
    PendingStaff pending = pendingStaffRepository.findById(id).orElse(null);
    if (pending == null) {
      return ResponseEntity.status(404).body("Pending registration not found.");
    }

    String role = body.get("role");
    if (!"WAITER".equals(role) && !"KITCHEN".equals(role)) {
      return ResponseEntity.status(400).body("Role must be WAITER or KITCHEN.");
    }

    User user = new User();
    user.setEmail(pending.getEmail());
    user.setFirstName(pending.getFirstName());
    user.setLastName(pending.getLastName());
    user.setUsername(pending.getEmail());
    user.setPassword(pending.getPassword());
    user.setRole(role);
    user.setOnline(false);
    user.setStaffCode(STAFF_CODE);
    User saved = userRepository.save(user);

    if ("WAITER".equals(role)) {
      Waiter waiter = new Waiter();
      waiter.setId(saved.getId());
      waiter.setUsername(saved.getEmail());
      waiter.setFirstName(saved.getFirstName());
      waiter.setLastName(saved.getLastName());
      waiter.setEmail(saved.getEmail());
      waiter.setOnline(false);
      waiterRepository.save(waiter);
    }

    pendingStaffRepository.delete(pending);
    return ResponseEntity.ok("Approved successfully.");
  }

  /**
   * Rejects and deletes a pending staff registration.
   *
   * @param id the pending staff id
   * @return 200 on success, 404 if not found
   */
  @DeleteMapping("/pending/{id}")
  public ResponseEntity<String> rejectPending(@PathVariable Long id) {
    PendingStaff pending = pendingStaffRepository.findById(id).orElse(null);
    if (pending == null) {
      return ResponseEntity.status(404).body("Pending registration not found.");
    }
    pendingStaffRepository.delete(pending);
    return ResponseEntity.ok("Rejected and removed.");
  }

  /**
   * Authenticates a user by email and password, sets them online, returns their role.
   *
   * @param body map containing email and password
   * @return a response containing the user's role or an error message
   */
  @PostMapping("/login")
  public ResponseEntity<String> login(@RequestBody Map<String, String> body) {
    String email = body.get("email");
    String password = body.get("password");

    User existing = userRepository.findByEmail(email);
    if (existing != null && passwordEncoder.matches(password, existing.getPassword())) {
      existing.setOnline(true);
      userRepository.save(existing);

      if ("WAITER".equals(existing.getRole())) {
        waiterRepository.findById(existing.getId()).ifPresent(waiter -> {
          waiter.setOnline(true);
          waiterRepository.save(waiter);
        });
      }

      return ResponseEntity.ok(existing.getRole());
    }
    return ResponseEntity.status(401)
        .body("Invalid email or password. Please try again.");
  }

  /**
   * Logs out a user by email, sets them offline, and unassigns them from any tables.
   *
   * @param payload map containing the email
   * @return 200 on success, 404 if user not found
   */
  @PostMapping("/logout")
  public ResponseEntity<String> logout(@RequestBody Map<String, String> payload) {
    String email = payload.get("email");
    User existing = userRepository.findByEmail(email);
    if (existing == null) {
      return ResponseEntity.status(404).body("User not found.");
    }

    existing.setOnline(false);
    userRepository.save(existing);

    if ("WAITER".equals(existing.getRole())) {
      waiterRepository.findById(existing.getId()).ifPresent(waiter -> {
        waiter.setOnline(false);
        waiterRepository.save(waiter);

        List<Table> assignedTables = tableRepository.findByWaiter(waiter);
        assignedTables.forEach(table -> table.setWaiter(null));
        tableRepository.saveAll(assignedTables);
      });
    }

    return ResponseEntity.ok("Logged out successfully.");
  }

  /**
   * Returns a user's details by email address.
   *
   * @param email the email to look up
   * @return the user's details, or 404 if not found
   */
  @GetMapping("/byEmail/{email}")
  public ResponseEntity<Map<String, Object>> getByEmail(@PathVariable String email) {
    User user = userRepository.findByEmail(email);
    if (user == null) {
      return ResponseEntity.notFound().build();
    }
    Map<String, Object> result = new HashMap<>();
    result.put("id", user.getId());
    result.put("role", user.getRole());
    result.put("email", user.getEmail());
    result.put("firstName", user.getFirstName());
    result.put("lastName", user.getLastName());
    return ResponseEntity.ok(result);
  }

  /**
   * Returns a user's details by username.
   *
   * @param username the username to look up
   * @return the user's details, or 404 if not found
   */
  @GetMapping("/byUsername/{username}")
  public ResponseEntity<Map<String, Object>> getByUsername(@PathVariable String username) {
    User user = userRepository.findByUsername(username);
    if (user == null) {
      return ResponseEntity.notFound().build();
    }
    Map<String, Object> result = new HashMap<>();
    result.put("id", user.getId());
    result.put("role", user.getRole());
    result.put("username", user.getUsername());
    return ResponseEntity.ok(result);
  }

  /**
   * Returns all users with a given role.
   *
   * @param role the role to filter by
   * @return list of users with that role
   */
  @GetMapping("/byRole/{role}")
  public ResponseEntity<List<User>> getByRole(@PathVariable String role) {
    return ResponseEntity.ok(userRepository.findByRole(role.toUpperCase()));
  }
}