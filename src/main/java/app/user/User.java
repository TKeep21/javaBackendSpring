package app.user;

public class User {
    private String name;
    private Form form;

    public User(String name, Form form){
        this.name = name;
        this.form = form;
    }

    public User(){
    }

    @Override
    public String toString() {
        return "User{name = " + name + " form = " + form + "}";
    }

    public String getName(){
        return name;
    }

    public void setName(String name){
        if (name!=null && !name.isEmpty()){
            this.name = name;
        }
    }

    public Form getForm(){
        return form;
    }

    public void setForm(Form form){
        if (form!=null) this.form = form;
    }

}
