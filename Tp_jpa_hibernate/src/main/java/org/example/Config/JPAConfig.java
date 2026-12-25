package org.example.Config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

public class JPAConfig {

        private static EntityManagerFactory emf=Persistence.createEntityManagerFactory("TPJpa");
        public static EntityManager getEntityManager(){
            return emf.createEntityManager();
        }
    }
