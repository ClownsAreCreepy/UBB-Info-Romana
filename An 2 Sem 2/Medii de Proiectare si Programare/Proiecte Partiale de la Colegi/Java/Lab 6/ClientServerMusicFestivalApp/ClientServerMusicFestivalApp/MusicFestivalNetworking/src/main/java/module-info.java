module ClientServerMusicFestivalApp.MusicFestivalNetworking.main {
    requires ClientServerMusicFestivalApp.MusicFestivalModel.main;
    requires ClientServerMusicFestivalApp.MusicFestivalServices.main;
    requires com.google.gson;
    requires java.rmi;
    requires org.apache.logging.log4j;
    requires java.desktop;

    exports exceptions;
    exports protocol;
    exports utils;
    exports dtos;
}