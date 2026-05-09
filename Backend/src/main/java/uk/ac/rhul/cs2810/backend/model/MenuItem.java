package uk.ac.rhul.cs2810.backend.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a menu item within the system.
 */
@Entity
@Table(name = "menu_item")
public class MenuItem {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private long id;

  private String name;

  @Column(columnDefinition = "TEXT")
  private String description;

  private BigDecimal price;

  private String image;

  private Integer calories;

  @Column(name = "preparing_time")
  private double preparingTime;

  @Column(name = "units")
  private int units;

  @ElementCollection(fetch = FetchType.EAGER)
  @CollectionTable(name = "menu_item_tags", joinColumns = @JoinColumn(name = "menu_item_id"))
  @Column(name = "tag")
  private List<String> tags = new ArrayList<>();

  @Column(name = "category")
  private String category;

  @Column(name = "is_available")
  private boolean isAvailable;

  @Column(name = "cost_price")
  private Double costPrice;

  /**
   * Default constructor required by JPA.
   */
  public MenuItem() {
    // Default constructor
  }

  /**
   * Constructs a menu item with the specified details.
   *
   * @param id            the unique identifier of the menu item
   * @param name          the name of the menu item
   * @param description   the description of the menu item
   * @param price         the price of the menu item
   * @param tags          the tags the menu item belongs to
   * @param category      category of food the item belongs to, i.e Main Side, Dessert
   * @param units         the number of units in stock for this menu item
   * @param isAvailable   indicates whether the menu item is available
   * @param preparingTime the preparation time of the menu item in minutes
   *        where the integer part is minutes and the decimal fraction represents
   *        partial minutes (e.g., 1.1 means 1 minute and 6 seconds).
   * @param costPrice     the cost price of the menu item to the restaurant
   */
  public MenuItem(long id, String name, String description, BigDecimal price, List<String> tags,
      String category, int units, boolean isAvailable, double preparingTime, Double costPrice) {
    this.id = id;
    this.name = name;
    this.description = description;
    this.price = price;
    this.tags = (tags == null) ? new ArrayList<>() : tags;
    this.category = category;
    this.units = units;
    this.isAvailable = isAvailable;
    this.preparingTime = preparingTime;
    this.costPrice = costPrice;
  }

  public long getId() {
    return id;
  }

  public void setId(long id) {
    this.id = id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public String getDescription() {
    return description;
  }

  public void setDescription(String description) {
    this.description = description;
  }

  public BigDecimal getPrice() {
    return price;
  }

  public void setPrice(BigDecimal price) {
    this.price = price;
  }

  public String getImage() {
    return image;
  }

  public void setImage(String image) {
    this.image = image;
  }

  public Integer getCalories() {
    return calories;
  }

  public void setCalories(Integer calories) {
    this.calories = calories;
  }

  public void setTags(List<String> tags) {
    this.tags = (tags == null) ? new ArrayList<>() : tags;
  }

  public List<String> getTags() {
    return this.tags;
  }

  public String getCategory() {
    return this.category;
  }

  public void setCategory(String category) {
    this.category = category;
  }

  public int getUnits() {
    return units;
  }

  public void setUnits(int units) {
    this.units = units;
  }

  public boolean getIsAvailable() {
    return isAvailable;
  }

  public void setIsAvailable(boolean isAvailable) {
    this.isAvailable = isAvailable;
  }

  public double getPreparingTime() {
    return preparingTime;
  }

  public void setPreparingTime(double preparingTime) {
    this.preparingTime = preparingTime;
  }

  public Double getCostPrice() {
    return costPrice;
  }

  public void setCostPrice(Double costPrice) {
    this.costPrice = costPrice;
  }

  /**
   * Calculates the minimum selling price required to achieve a 60% profit margin.
   *
   * @return the minimum price needed for a 60% profit margin
   */
  @JsonIgnore
  public Double getMinPriceForMargin() {
    return costPrice / 0.40;
  }

  /**
   * Adds a tag to the menu item.
   *
   * @param tag the tag to add
   */
  public void addTag(String tag) {
    this.tags.add(tag);
  }

  /**
   * Removes a tag from the menu item.
   *
   * @param tag the tag to remove
   */
  public void removeTag(String tag) {
    this.tags.remove(tag);
  }
}