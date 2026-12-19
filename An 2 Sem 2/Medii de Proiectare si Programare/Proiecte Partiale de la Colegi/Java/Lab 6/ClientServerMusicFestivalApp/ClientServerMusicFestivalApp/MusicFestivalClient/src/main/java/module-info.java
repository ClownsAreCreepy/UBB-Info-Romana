module ClientServerMusicFestivalApp.MusicFestivalClient.main {
    requires ClientServerMusicFestivalApp.MusicFestivalNetworking.main;
    requires ClientServerMusicFestivalApp.MusicFestivalServices.main;
    requires ClientServerMusicFestivalApp.MusicFestivalModel.main;
    requires javafx.base;
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires org.apache.logging.log4j;
    requires org.apache.logging.log4j.core;
    requires org.slf4j;
}