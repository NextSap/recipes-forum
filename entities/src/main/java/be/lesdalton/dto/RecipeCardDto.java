package be.lesdalton.dto;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.io.Serializable;

public class RecipeCardDto implements Serializable  {

    //=================== ATTRIBUTS ===============================
    private int id;
    private String author;
    private String name;
    private int viewsCount;
    private LocalDate publicationDate;
    private List<String> tags;

    //=================== GET/SET ===============================
    public int getId() { return id;    }
    public void setId(int id) { this.id = id;    }

    public String getAuthor() { return author;    }
    public void setAuthor(String author) { this.author = author;    }

    public String getName() { return name;    }
    public void setName(String name) { this.name = name;    }

    public int getViewsCount() { return viewsCount;    }
    public void setViewsCount(int viewsCount) { this.viewsCount = viewsCount;    }

    public LocalDate getPublicationDate() { return publicationDate; }
    public void setPublicationDate(LocalDate publicationDate) { this.publicationDate = publicationDate; }

    public List<String> getTags() { return tags;    }
    public void setTags(List<String> tags) { this.tags = tags; }


//=================== CONSTRUCTEURS ===============================

    public  RecipeCardDto(){ }

    public RecipeCardDto(int id, String author, String name, int viewsCount, LocalDate publicationDate, List<String> tags){
        this.id = id;
        this.author = author;
        this.name = name;
        this.viewsCount = viewsCount;
        this.publicationDate = publicationDate;
        this.tags = tags;
    }
}
