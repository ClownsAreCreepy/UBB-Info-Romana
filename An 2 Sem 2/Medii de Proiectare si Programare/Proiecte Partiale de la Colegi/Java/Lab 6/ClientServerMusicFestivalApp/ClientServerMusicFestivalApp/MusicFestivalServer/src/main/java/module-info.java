module ClientServerMusicFestivalApp.MusicFestivalServer.main {
    requires ClientServerMusicFestivalApp.MusicFestivalModel.main;
    requires ClientServerMusicFestivalApp.MusicFestivalNetworking.main;
    requires ClientServerMusicFestivalApp.MusicFestivalPersistence.main;
    requires java.rmi;
    requires org.apache.logging.log4j;
    requires ClientServerMusicFestivalApp.MusicFestivalServices.main;
}