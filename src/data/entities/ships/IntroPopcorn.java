package data.entities.ships;

import org.joml.*;

import graphics.models.*;

import game.*;
import game.two.*;
import game.three.*;

import data.entities.projectiles.*;

import java.lang.Math;

import static game.Game.*;
import static game.BulletTools.*;

public class IntroPopcorn extends Ship {
	
	float lifeTime;
	boolean leftSide;
	
	public IntroPopcorn(Vector3f pos, boolean leftSide) {
		
		super(null, null, null, null, 1);
		
		this.pos = pos;
		this.leftSide = leftSide;
		
		Vector2f pos2d = new Vector2f(pos.x, pos.z);
		entity2d = new Entity2D(pos2d, new Hitbox2D(pos2d, 0.0f, 5.0f, 5.0f));
		entity3d = new Entity3D(pos, new Hitbox3D(pos, rot, 5.0f, 5.0f, 1.5f));
		
		model = decoder().importModel("popcorn/popcorn.rsr");
		model.setAnimation(new IntroPopcornAnimation(this.pos, this.rot));
		
		path = new IntroPopcornPath(leftSide);
		
	}
	
	@Override
	public void updateLogic(double dt) {
		
		if (lifeTime < 1.0f) {
			
			lifeTime += dt;
			
			if (lifeTime >= 1.0f)
				bullet(new Vector3f(pos.x, pos.y, pos.z), pointTo(pos, player().getPos()), 10.0f, BulletType.TEST_BULLET);
			
		}
		
	}
	
	@Override
	public int getScore() {return 100;}
	
}

class IntroPopcornPath extends Path {
	
	float roll = 1.0f;
	boolean leftSide;
	
	public IntroPopcornPath(boolean leftSide) {super(); this.leftSide = leftSide;}
	
	@Override
	public void getTime(Vector3f pos, Vector3f rot, double dt) {
		
		if (pos.x < -40.0f || pos.x > 40.0f) {pos.z = -100.0f; return;}
		
		if (getT() < 1.0)
			pos.x += (leftSide ? -3 : 3) * dt;
		else {
			pos.x += (leftSide ? -3 : 3) * roll * dt;
			if (roll < 8.0f) roll *= 1.04f; else roll = 8.0f;
			rot.z = (float) (Math.toRadians(6.43 * (roll - 1.0)) * (leftSide ? -0.8 : 0.8));
		}
		
		double yDecr = 5.0 / ((getT() + 1) / 2) * dt;
		pos.y -= yDecr;
		pos.z -= yDecr;
		
	}
	
}

class IntroPopcornAnimation extends Animation {
	
	Vector3f pos;
	Vector3f rot;
	
	public IntroPopcornAnimation(Vector3f pos, Vector3f rot) {
		super(null, Double.MAX_VALUE);
		this.pos = pos;
		this.rot = rot;
	}
	
	@Override
	public Matrix4f getTransform(String name) {
		
		if (name.equals("popcorn"))
			return new Matrix4f().translate(pos).rotate(rot.x, 1.0f, 0.0f, 0.0f).rotate(rot.y + (float) Math.PI, 0.0f, 1.0f, 0.0f).rotate(rot.z, 0.0f, 0.0f, 1.0f);
		
		return new Matrix4f();
		
	}
	
}