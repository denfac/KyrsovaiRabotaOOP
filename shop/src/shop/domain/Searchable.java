package shop.domain;

public interface Searchable {
    boolean matches(String keyword);
}