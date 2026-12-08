const CATEGORY_NAMES = {
    FRUTAS_VERDURAS: 'Frutas y verduras',
    PANADERIA: 'Panadería',
    LACTEOS: 'Lácteos',
    CARNES: 'Carnes',
    COMIDA_PREPARADA: 'Comida preparada',
    BEBIDAS: 'Bebidas',
    OTROS: 'Otros'
};

const CATEGORY_CLASS_NAMES = {
    FRUTAS_VERDURAS: 'fruits',
    PANADERIA: 'bakery',
    LACTEOS: 'dairy',
    CARNES: 'meat',
    COMIDA_PREPARADA: 'prepared',
    BEBIDAS: 'drinks',
    OTROS: 'other'
};

export function categoryName(category) {
    return CATEGORY_NAMES[category] || category || CATEGORY_NAMES.OTROS;
}

export function categoryBadgeClass(category) {
    return `category-badge category-${CATEGORY_CLASS_NAMES[category] || 'other'}`;
}
