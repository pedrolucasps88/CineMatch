package br.com.cinematch.model;
import jakarta.persistence.*;
@Entity
@Table(name = "usersPreference")
public class UserPreference {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false) 
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @Column(name="tmdb_genre_id")
    private Integer tmdbGenreId;
    @Column(nullable=false)
    private String genre;
    private Integer initialWeight;
    private Integer preferenceWeight;

    public UserPreference(){}

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public User getUser() {
        return user;
    }
    public void setUser(User user) {
        this.user = user;
    }
    public String getGenre() {
        return genre;
    }
    public void setGenre(String genre) {
        this.genre = genre;
    }
    public int getPreferenceWeight() {
        return preferenceWeight;
    }
    public void setPreferenceWeight(int preferenceWeight) {
        this.preferenceWeight = preferenceWeight;
    }

    public Integer getTmdbGenreId() {
        return tmdbGenreId;
    }

    public void setTmdbGenreId(Integer tmdbGenreId) {
        this.tmdbGenreId = tmdbGenreId;
    }

    public Integer getInitialWeight() {
        return initialWeight;
    }

    public void setInitialWeight(Integer initialWeight) {
        this.initialWeight = initialWeight;
    }

    

}
