package data.entities.ships;

import org.joml.*;

import graphics.models.*;

import game.*;
import game.two.*;
import game.three.*;

import data.entities.projectiles.*;

import java.lang.Math;

import static game.Game.*;
import static game.STGTools.*;

public class SwarmPopcorn extends Ship {
	
	float lifeTime;
	
	public SwarmPopcorn(Vector3f pos) {
		
		super(
			new Entity2D(
				new Vector2f(pos.x, pos.z),
				new Hitbox2D[] {new Hitbox2D(new Vector2f(pos.x, pos.z), new Vector2f(0.0f), 0.0f, 5.0f, 5.0f)}
			),
			new Entity3D(pos, new Hitbox3D[] {new Hitbox3D(pos, new Vector3f(0.0f), new Vector3f(0.0f), 5.0f, 5.0f, 1.5f)}),
			decoder().importModel("popcorn/popcorn.rsr"),
			new SwarmPopcornPath(), 1
		);
		
		this.pos = pos;
		
		model.setAnimation(new SwarmPopcornAnimation(this.pos));
		
	}
	
	@Override
	public void updateLogic(double dt) {
		
		lifeTime += dt;
			
		if (lifeTime > 0.75f) {
			
			lifeTime -= 0.75f;
			
			bullet(new Vector3f(pos.x, pos.y, pos.z), new Vector3f(0.0f, (float) Math.toRadians(180), 0.0f), 30.0f, BulletType.TEST_BULLET);
			
		}
		
	}
	
	@Override
	public int getScore() {return 100;}
	
}

class SwarmPopcornPath extends Path {
	
	float roll = 1.0f;
	
	public SwarmPopcornPath() {super();}
	
	@Override
	public void getTime(Vector3f pos, Vector3f rot, double dt) {
		
		pos.z -= 0.2f;
		
	}
	
}

class SwarmPopcornAnimation extends Animation {
	
	Vector3f pos;
	Vector3f rot;
	
	public SwarmPopcornAnimation(Vector3f pos) {
		super(null, Double.MAX_VALUE);
		this.pos = pos;
	}
	
	@Override
	public Matrix4f getTransform(String name) {
		
		if (name.equals("popcorn"))
			return new Matrix4f().translate(pos).rotate((float) Math.PI, 0.0f, 1.0f, 0.0f);
		
		return new Matrix4f();
		
	}
	
}