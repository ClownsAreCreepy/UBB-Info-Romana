module ClientServerMusicFestivalApp.MusicFestivalPersistence.main {
    requires ClientServerMusicFestivalApp.MusicFestivalModel.main;
    requires ClientServerMusicFestivalApp.MusicFestivalNetworking.main;
    requires java.sql;
    requires org.apache.logging.log4j;

    exports db_utils;
    exports repository;
}