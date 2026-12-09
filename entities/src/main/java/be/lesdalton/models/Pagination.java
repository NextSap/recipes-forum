package be.lesdalton.models;

public class Pagination {

    private int page;
    private int size;

    public int getPage() { return page; }
    public void setPage(int page) {
        if (page < 1){
            throw new IllegalArgumentException("Valeur de page incorrecte");
        }
        this.page = page;
    }

    public int getSize() { return size; }
    public void setSize(int size) {
        if(size < 1){
            throw new IllegalArgumentException("Taille incorrecte");
        }
        this.size = size;
    }

    public Pagination(){ }
    public Pagination(int size, int page){
        this.page = page;
        this.size = size;
    }
}
