package in.ac.iitd.db362.operators;

import in.ac.iitd.db362.storage.Tuple;

/**
 * The filter operator produces tuples that satisfy the predicate
 * TODO: Implement the open(), next(), and close() methods.
 *
 * Do not change the constructor and member variables or getters
 * Do not remove logging! otherwise your test cases will fail!
 */
public class FilterOperator extends OperatorBase implements Operator {
    private Operator child;
    private Predicate predicate;
    private boolean faulty;

    public FilterOperator(Operator child, Predicate predicate) {
        this.child = child;
        this.predicate = predicate;
    }

    public void setfaulty(boolean fault)
    {
        this.faulty=fault;
    }

    @Override
    public void open() {
        // DO NOT REMOVE LOGGING ---
        logger.trace("Open()");
        // ------------------------

        //TODO: Implement me!
        child.open();
    }

    @Override
    public Tuple next() {
        // DO NOT REMOVE LOGGING ---
        logger.trace("Next()");
        // -------------------------

        //TODO: Implement me!

        if(faulty)
        {
            // System.out.println("faulty so returning null");
            return null;
        }
        while(true)
        {
            Tuple nexTuple=child.next();
            if(nexTuple==null)
            {
                // close();
                return null;
            }
            if(predicate.evaluate(nexTuple)) return nexTuple;
        }
        // remove and return the next tuple
        // throw new RuntimeException("Method not yet implemented");
    }

    @Override
    public void close() {
        // DO NOT REMOVE LOGGING ---
        logger.trace("Close()");
        // -------------------------

        //TODO: Implement me!
        child.close();
    }


    // Do not remove these methods!
    public Operator getChild() {
        return child;
    }

    public Predicate getPredicate() {
        return predicate;
    }
}
