package ru.tkachenko.businesslogic.services.carfilters.models;

public interface FilterNodeLink extends FilterNode {
    FilterNodeLink addNext(FilterNodeLink link);
}
