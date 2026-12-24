package fr.ensicaen.genielogiciel.project;

import fr.ensicaen.genielogiciel.project.model.MachineM1;
import fr.ensicaen.genielogiciel.project.presenter.Presenter;
import fr.ensicaen.genielogiciel.project.view.L10n;
import fr.ensicaen.genielogiciel.project.view.MainView;
import javafx.application.Application;
import javafx.stage.Stage;

import java.util.Locale;
import java.util.Map;

public final class Main extends Application {

    @Override
    public void start( final Stage primaryStage ) throws Exception {
        final Locale locale = new Locale.Builder().setLanguage("fr").setRegion("FR").build();
        L10n.setLocale(locale);
        primaryStage.setTitle(L10n.getString("project.title"));

        // Assemblage MVP : la View et le Presenter se connaissent, le Presenter pilote le modèle.
        MainView view = MainView.MainViewFactory.createView(primaryStage);
        Presenter presenter = new Presenter(view, Map.of());
        presenter.setCatalog(Map.of("M1", MachineM1::new));
        view.setPresenter(presenter);

        // MVP1 : une seule machine M1 dans la cellule.
        presenter.addMachine("M1");
        presenter.initialize();
        view.show();
    }
}
