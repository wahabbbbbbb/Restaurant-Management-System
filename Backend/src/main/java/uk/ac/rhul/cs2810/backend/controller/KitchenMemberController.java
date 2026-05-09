package uk.ac.rhul.cs2810.backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uk.ac.rhul.cs2810.backend.model.KitchenMember;
import uk.ac.rhul.cs2810.backend.repository.KitchenMemberRepository;

/**
 * Controller for handling KitchenMember related requests. Preserves the
 * original entity logic and simply exposes CRUD operations.
 */
@RestController
@RequestMapping("/kitchen-members")
public class KitchenMemberController {

  private final KitchenMemberRepository repository;

  /**
   * Constructor injection of the repository.
   *
   * @param repository the KitchenMember repository
   */
  @Autowired
  public KitchenMemberController(KitchenMemberRepository repository) {
    this.repository = repository;
  }

  /**
   * Creates a new KitchenMember.
   *
   * @param member the member to create
   * @return the saved KitchenMember
   */
  @PostMapping
  public KitchenMember createMember(@RequestBody KitchenMember member) {
    return repository.save(member);
  }

  /**
   * Returns a KitchenMember by ID.
   *
   * @param id the ID of the member
   * @return the found KitchenMember (or null if not found)
   */
  @GetMapping("/{id}")
  public KitchenMember getMemberById(@PathVariable Long id) {
    return repository.findById(id).orElse(null);
  }

  /**
   * Returns all KitchenMembers.
   *
   * @return all members
   */
  @GetMapping
  public Iterable<KitchenMember> getAllMembers() {
    return repository.findAll();
  }

  /**
   * Updates an existing KitchenMember.
   *
   * @param id            the ID of the member to update
   * @param updatedMember the updated member data
   * @return the updated KitchenMemberx1
   */
  @PutMapping("/{id}")
  public KitchenMember updateMember(@PathVariable Long id,
           @RequestBody KitchenMember updatedMember) {
    return repository.findById(id).map(member -> {
      member.setFirstName(updatedMember.getFirstName());
      member.setLastName(updatedMember.getLastName());
      member.setEmail(updatedMember.getEmail());
      return repository.save(member);
    }).orElse(null);
  }

  /**
   * Deletes a KitchenMember by ID.
   *
   * @param id the ID of the member to delete
   */
  @DeleteMapping("/{id}")
  public void deleteMember(@PathVariable Long id) {
    repository.deleteById(id);
  }
}