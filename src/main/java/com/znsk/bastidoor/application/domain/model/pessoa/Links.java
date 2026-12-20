package com.znsk.bastidoor.application.domain.model.pessoa;

public record Links(String spotify, String soundcloud, String instagram, String youtube) {

    public static final Links NENHUM = new Links(null,null,null,null);

    public Links {
        spotify = vazioViraNulo(spotify);
        soundcloud = vazioViraNulo(soundcloud);
        instagram = vazioViraNulo(instagram);
        youtube = vazioViraNulo(youtube);
    }

    private static String vazioViraNulo(String texto){
        return texto == null || texto.isBlank() ? null : texto.strip();
    }

}
