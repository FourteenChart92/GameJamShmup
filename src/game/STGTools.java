package game;

import org.joml.*;

import game.Projectile;

import data.entities.projectiles.*;

import java.lang.Math;

import static game.Game.*;

public class STGTools {
	
	public enum BulletType {
		
		TEST_BULLET,
		DIR_BULLET
		
	}
	
	public static void bullet(Vector3f pos, Vector3f rot, float speed, BulletType type) {
		
		Projectile bullet;
		
		switch (type) {
			
			case TEST_BULLET:
				bullet = new TestBullet(pos, rot, speed);
				break;
			
			// case DIR_BULLET:
				// bullet = new DirBullet();
			
			default:
				bullet = new TestBullet(pos, rot, speed); // Replace this with anything, just make sure you give bullet a value
				System.out.println("Bogus bullet type argument for BulletTools.shoot(): " + type);
			
		}
		
		bullet.start();
		projectiles().add(bullet);
		
	}
	
	public static void ship(Ship ship) {
		ship.start();
		ships().add(ship);
	}
	
	public static Vector3f pointTo(Vector3f a, Vector3f b) {
		Vector3f normalized = new Vector3f(b).sub(a).normalize();
		return new Vector3f((float) -Math.asin(normalized.y), (float) Math.atan2(normalized.x, normalized.z), 0.0f);
	}
	
	public static float pointTo(Vector2f a, Vector2f b) {
		return (float) Math.atan2(b.x - a.x, b.y - a.y);
	}
	
	public static Vector3f dirToAngles(Vector3f dir)
	{
		return new Vector3f((float) -Math.asin(dir.y), (float) Math.atan2(dir.z, dir.x), 0.0f);
	}
	
	public static Vector3f anglesToDir(Vector3f angles)
	{
		return new Vector3f((float) (Math.cos(angles.y) * Math.cos(angles.x)), (float) -Math.sin(angles.x), (float) (Math.sin(angles.y) * Math.cos(angles.x)));
	}
	
}