package ar.uba.fi.ingsoft1.todo_template.field;


record FieldResponseDTO(
        Long id,
        String name,
        String zone,
        String address,
        GrassType grass,
        boolean ilumination,
        double rating,
        double pricePerHour,
        String imageUrl
        ) {

}
