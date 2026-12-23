package com.ohm.compat;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

/**
 * Métodos do Epic Fight achados por reflexão e guardados por classe (0.9.3). {@code getMethods()} copia a lista inteira de
 * métodos a cada chamada; feito várias vezes por tick e por quadro, isso só produzia lixo para o coletor. Cliente e servidor
 * integrado chamam de linhas de execução diferentes, por isso o mapa é concorrente. A ausência também fica guardada.
 */
final class Calls {
    private record Key(Class<?> type, String name) {}

    private static final Map<Key, Optional<Method>> found = new ConcurrentHashMap<>();

    private Calls() {}

    /** Primeiro método público com este nome que atende à condição, ou null. {@code name} + classe identificam a busca. */
    static Method find(Class<?> type, String name, Predicate<Method> fits) {
        Key k = new Key(type, name);
        Optional<Method> m = found.get(k);
        if (m == null) {
            m = Optional.empty();
            for (Method c : type.getMethods()) if (c.getName().equals(name) && fits.test(c)) { m = Optional.of(c); break; }
            found.put(k, m);
        }
        return m.orElse(null);
    }

    /** Método público sem parâmetros, ou null. */
    static Method plain(Object target, String name) {
        return find(target.getClass(), name, m -> m.getParameterCount() == 0);
    }

    /** Chama um método público sem parâmetros; falha como {@code getMethod} se ele não existir. */
    static Object call(Object target, String name) throws ReflectiveOperationException {
        Method m = plain(target, name);
        if (m == null) throw new NoSuchMethodException(target.getClass().getName() + "." + name);
        return m.invoke(target);
    }
}
