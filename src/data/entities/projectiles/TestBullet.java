package data.entities.projectiles;

import org.joml.*;

import graphics.models.*;

import game.*;
import game.two.*;
import game.three.*;

import java.lang.Math;

import static game.Game.*;

public class TestBullet extends Projectile {
	
	float speed = 1.0f;
	
	public TestBullet(Vector3f pos, Vector3f rot, float speed) {
		
		super(
			new Entity2D(
				new Vector2f(pos.x, pos.z),
				new Hitbox2D[] {new Hitbox2D(new Vector2f(pos.x, pos.z), new Vector2f(0.0f), rot.y, 0.5f, 0.5f)}
			),
			new Entity3D(pos, new Hitbox3D[] {new Hitbox3D(pos, new Vector3f(0.0f), rot, 0.5f, 0.5f, 0.5f)}),
			decoder().importModel("container/container.rsr"),
			null, 10, false
		);
		
		this.pos = pos;
		this.rot = rot;
		this.speed = speed;
		
		this.path = new TestBulletPath(speed);
		
		model.setAnimation(new TestBulletAnimation(pos, rot));
		model.update(0.0);
		
	}
	
	@Override
	public void updateLogic(double dt) {}
	
}

class TestBulletPath extends Path {
	
	public float speed = 1.0f;
	
	public TestBulletPath(float speed) {super(); this.speed = speed;}
	
	@Override
	public void getTime(Vector3f pos, Vector3f rot, double dt) {
		
		pos.x += Math.sin(rot.y) * speed * dt;
		pos.y -= Math.sin(rot.x) * speed * dt;
		pos.z += Math.cos(rot.y) * speed * dt;
		
	}
	
}

class TestBulletAnimation extends Animation {
	
	Vector3f pos, rot;
	
	public TestBulletAnimation(Vector3f pos, Vector3f rot) {
		super(null, Double.MAX_VALUE);
		this.pos = pos;
		this.rot = rot;
	}
	
	@Override
	public Matrix4f getTransform(String name) {
		if (name.equals("container"))
			return new Matrix4f().translate(pos).rotate(rot.x, 1.0f, 0.0f, 0.0f).rotate(rot.y, 0.0f, 1.0f, 0.0f).rotate(rot.z, 0.0f, 0.0f, 1.0f);
		
		return new Matrix4f();
	}
	
}