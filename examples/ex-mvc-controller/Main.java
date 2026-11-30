// Plays the role of Spring's DispatcherServlet: it calls the controller like a real request would.
void main() {
    var controller = new AccountController(new AccountService());

    var model = new Model();
    String view = controller.show("DE01", model);
    IO.println("GET  /accounts/DE01          -> view '" + view + "', model " + model);

    model = new Model();
    view = controller.show("XX99", model);
    IO.println("GET  /accounts/XX99          -> view '" + view + "', model " + model);

    model = new Model();
    view = controller.deposit("DE01", 250, model);
    IO.println("POST /accounts/DE01/deposit  -> view '" + view + "', model " + model);

    model = new Model();
    view = controller.deposit("DE01", -5, model);
    IO.println("POST /accounts/DE01/deposit  -> view '" + view + "', model " + model);
}
