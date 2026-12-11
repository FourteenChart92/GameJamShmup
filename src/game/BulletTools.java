package game;

import org.joml.*;

import game.Projectile;

import data.entities.projectiles.*;

import static game.Game.*;

public class BulletTools {
	
	public enum BulletType {
		
		TEST_BULLET
		
	}
	
	public static void bullet(Vector3f pos, Vector3f rot, float speed, BulletType type) {
		
		Projectile bullet;
		
		switch (type) {
			
			case TEST_BULLET:
				bullet = new TestBullet(pos, rot, speed);
				break;
			
			default:
				bullet = new TestBullet(pos, rot, speed); // Replace this with anything, just make sure you give bullet a value
				System.out.println("Bogus bullet type argument for BulletTools.shoot(): " + type);
			
		}
		
		bullet.start();
		projectiles().add(bullet);
		scene().addModel(bullet.getModel());
		
	}
	
}